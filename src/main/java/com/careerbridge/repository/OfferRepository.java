package com.careerbridge.repository;

import com.careerbridge.entity.Offer;
import com.careerbridge.entity.OfferStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {
    Optional<Offer> findByApplication_ApplicationId(Long applicationId);
    Optional<Offer> findByOfferIdAndApplication_Student_StudentId(Long offerId, Long studentId);
    Page<Offer> findByApplication_Student_StudentIdOrderByOfferDateDesc(Long studentId, Pageable pageable);
    Page<Offer> findByOfferStatusOrderByOfferDateDesc(OfferStatus status, Pageable pageable);
    Page<Offer> findAllByOrderByOfferDateDesc(Pageable pageable);
    List<Offer> findByOfferStatusAndOfferExpiryDateBefore(OfferStatus status, LocalDate date);
    long countByOfferStatus(OfferStatus status);
}
