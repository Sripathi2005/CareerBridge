package com.careerbridge.service;

import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.exception.BusinessRuleException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enforces the documented CareerBridge application state machine.
 */
public final class ApplicationStatusTransitionValidator {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED =
            new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED.put(ApplicationStatus.APPLIED,
                EnumSet.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.NOT_SELECTED, ApplicationStatus.WITHDRAWN));
        ALLOWED.put(ApplicationStatus.SHORTLISTED,
                EnumSet.of(ApplicationStatus.IN_PROCESS, ApplicationStatus.NOT_SELECTED, ApplicationStatus.WITHDRAWN));
        ALLOWED.put(ApplicationStatus.IN_PROCESS,
                EnumSet.of(ApplicationStatus.SELECTED, ApplicationStatus.NOT_SELECTED, ApplicationStatus.WITHDRAWN));
        ALLOWED.put(ApplicationStatus.SELECTED,
                EnumSet.of(ApplicationStatus.OFFERED, ApplicationStatus.NOT_SELECTED));
        // Terminal states
        ALLOWED.put(ApplicationStatus.OFFERED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.NOT_SELECTED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED.put(ApplicationStatus.WITHDRAWN, EnumSet.noneOf(ApplicationStatus.class));
    }

    private ApplicationStatusTransitionValidator() {
    }

    public static boolean isAllowed(ApplicationStatus from, ApplicationStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return ALLOWED.getOrDefault(from, EnumSet.noneOf(ApplicationStatus.class)).contains(to);
    }

    public static Set<ApplicationStatus> allowedNext(ApplicationStatus from) {
        if (from == null) {
            return EnumSet.noneOf(ApplicationStatus.class);
        }
        return EnumSet.copyOf(ALLOWED.getOrDefault(from, EnumSet.noneOf(ApplicationStatus.class)));
    }

    public static void validate(ApplicationStatus from, ApplicationStatus to) {
        if (!isAllowed(from, to)) {
            throw new BusinessRuleException(
                    "Invalid application status transition from " + from + " to " + to + ".");
        }
    }
}
