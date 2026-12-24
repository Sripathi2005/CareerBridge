package com.careerbridge.service;

import com.careerbridge.entity.*;
import com.careerbridge.exception.AccessForbiddenException;
import com.careerbridge.exception.BusinessRuleException;
import com.careerbridge.exception.ResourceNotFoundException;
import com.careerbridge.repository.ApplicationRepository;
import com.careerbridge.repository.OfferRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationService applicationService;
    private final NotificationService notificationService;

    public OfferService(OfferRepository offerRepository,
                        ApplicationRepository applicationRepository,
                        ApplicationService applicationService,
                        NotificationService notificationService) {
        this.offerRepository = offerRepository;
        this.applicationRepository = applicationRepository;
        this.applicationService = applicationService;
        this.notificationService = notificationService;
    }

    /**
     * Releases an offer for a SELECTED application, moves application to OFFERED
     * via ApplicationService.changeStatus (writing history), and notifies the student.
     */
    @Transactional
    public Offer createOffer(Long applicationId, BigDecimal offeredPackage, LocalDate offerDate,
                             LocalDate joiningDate, LocalDate expiryDate, User officer) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        if (app.getApplicationStatus() != ApplicationStatus.SELECTED) {
            throw new BusinessRuleException("Offers can only be created for applications in SELECTED status.");
        }
        if (offerRepository.findByApplication_ApplicationId(applicationId).isPresent()) {
            throw new BusinessRuleException("An offer already exists for this application.");
        }
        if (offeredPackage == null || offeredPackage.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Offered package must be non-negative.");
        }
        if (offerDate == null) {
            offerDate = LocalDate.now();
        }
        if (expiryDate != null && expiryDate.isBefore(offerDate)) {
            throw new BusinessRuleException("Offer expiry date cannot be before offer date.");
        }

        Offer offer = new Offer();
        offer.setApplication(app);
        offer.setOfferedPackage(offeredPackage);
        offer.setOfferDate(offerDate);
        offer.setJoiningDate(joiningDate);
        offer.setOfferExpiryDate(expiryDate);
        offer.setOfferStatus(OfferStatus.PENDING);
        offer = offerRepository.save(offer);

        applicationService.changeStatus(applicationId, ApplicationStatus.OFFERED, officer,
                "Offer released: " + offeredPackage.toPlainString() + " LPA");

        notificationService.notifyUser(
                app.getStudent().getUser(),
                "Congratulations! Offer Received",
                app.getJob().getCompany().getCompanyName() + " offered you "
                        + offeredPackage.toPlainString() + " LPA for " + app.getJob().getJobTitle() + ".",
                NotificationType.OFFER,
                "OFFER",
                offer.getOfferId()
        );
        return offer;
    }

    @Transactional
    public Offer updateOffer(Long offerId, BigDecimal offeredPackage, LocalDate joiningDate,
                             LocalDate expiryDate, OfferStatus status) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found."));
        if (offeredPackage != null && offeredPackage.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Offered package must be non-negative.");
        }
        if (offeredPackage != null) {
            offer.setOfferedPackage(offeredPackage);
        }
        offer.setJoiningDate(joiningDate);
        offer.setOfferExpiryDate(expiryDate);
        if (status != null) {
            offer.setOfferStatus(status);
        }
        return offerRepository.save(offer);
    }

    @Transactional
    public Offer respondAsStudent(Student student, Long offerId, OfferStatus decision) {
        if (decision != OfferStatus.ACCEPTED && decision != OfferStatus.DECLINED) {
            throw new BusinessRuleException("Decision must be ACCEPTED or DECLINED.");
        }
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found."));

        if (!offer.getApplication().getStudent().getStudentId().equals(student.getStudentId())) {
            throw new AccessForbiddenException("You cannot respond to another student's offer.");
        }

        // Lazy expiry check on read/action
        expireIfPastDue(offer);
        if (offer.getOfferStatus() != OfferStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING offers can be accepted or declined (current: " + offer.getOfferStatus() + ").");
        }

        offer.setOfferStatus(decision);
        offer.setRespondedAt(LocalDateTime.now());
        return offerRepository.save(offer);
    }

    @Transactional
    public Page<Offer> getAllOffers(OfferStatus status, Pageable pageable) {
        expireOverdueOffers();
        if (status != null) {
            return offerRepository.findByOfferStatusOrderByOfferDateDesc(status, pageable);
        }
        return offerRepository.findAllByOrderByOfferDateDesc(pageable);
    }

    @Transactional
    public Page<Offer> getStudentOffers(Long studentId, Pageable pageable) {
        expireOverdueOffers();
        return offerRepository.findByApplication_Student_StudentIdOrderByOfferDateDesc(studentId, pageable);
    }

    @Transactional
    public Offer findById(Long offerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found."));
        expireIfPastDue(offer);
        return offer;
    }

    /**
     * Marks any PENDING offer whose expiry date has passed as EXPIRED.
     * Runs hourly and also called when offers are read.
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public int expireOverdueOffers() {
        List<Offer> overdue = offerRepository.findByOfferStatusAndOfferExpiryDateBefore(
                OfferStatus.PENDING, LocalDate.now());
        for (Offer offer : overdue) {
            offer.setOfferStatus(OfferStatus.EXPIRED);
            offerRepository.save(offer);
        }
        return overdue.size();
    }

    private void expireIfPastDue(Offer offer) {
        if (offer.getOfferStatus() == OfferStatus.PENDING
                && offer.getOfferExpiryDate() != null
                && offer.getOfferExpiryDate().isBefore(LocalDate.now())) {
            offer.setOfferStatus(OfferStatus.EXPIRED);
            offerRepository.save(offer);
        }
    }
}
