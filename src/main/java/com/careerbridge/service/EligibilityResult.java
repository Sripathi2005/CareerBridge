package com.careerbridge.service;

import java.util.Collections;
import java.util.List;

public class EligibilityResult {

    private final boolean eligible;
    private final List<String> reasons;

    public EligibilityResult(boolean eligible, List<String> reasons) {
        this.eligible = eligible;
        this.reasons = reasons == null ? Collections.emptyList() : Collections.unmodifiableList(reasons);
    }

    public boolean isEligible() {
        return eligible;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public String getReasonsSummary() {
        return reasons.isEmpty() ? null : String.join("; ", reasons);
    }
}
