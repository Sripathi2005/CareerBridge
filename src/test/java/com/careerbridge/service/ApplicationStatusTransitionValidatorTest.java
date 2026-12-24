package com.careerbridge.service;

import com.careerbridge.entity.ApplicationStatus;
import com.careerbridge.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationStatusTransitionValidatorTest {

    @Test
    void allowsDocumentedForwardTransitions() {
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.APPLIED, ApplicationStatus.SHORTLISTED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.APPLIED, ApplicationStatus.NOT_SELECTED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.APPLIED, ApplicationStatus.WITHDRAWN)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SHORTLISTED, ApplicationStatus.IN_PROCESS)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SHORTLISTED, ApplicationStatus.NOT_SELECTED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SHORTLISTED, ApplicationStatus.WITHDRAWN)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.IN_PROCESS, ApplicationStatus.SELECTED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.IN_PROCESS, ApplicationStatus.NOT_SELECTED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.IN_PROCESS, ApplicationStatus.WITHDRAWN)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SELECTED, ApplicationStatus.OFFERED)).isTrue();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SELECTED, ApplicationStatus.NOT_SELECTED)).isTrue();
    }

    @Test
    void rejectsSkippingOrReversingTransitions() {
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.APPLIED, ApplicationStatus.SELECTED)).isFalse();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.APPLIED, ApplicationStatus.OFFERED)).isFalse();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SELECTED, ApplicationStatus.WITHDRAWN)).isFalse();
        assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.SELECTED, ApplicationStatus.APPLIED)).isFalse();
    }

    @Test
    void rejectsTransitionsOutOfTerminalStates() {
        for (ApplicationStatus target : ApplicationStatus.values()) {
            assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.OFFERED, target)).isFalse();
            assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.NOT_SELECTED, target)).isFalse();
            assertThat(ApplicationStatusTransitionValidator.isAllowed(ApplicationStatus.WITHDRAWN, target)).isFalse();
        }
        assertThatThrownBy(() -> ApplicationStatusTransitionValidator.validate(ApplicationStatus.WITHDRAWN, ApplicationStatus.APPLIED))
                .isInstanceOf(BusinessRuleException.class);
    }
}
