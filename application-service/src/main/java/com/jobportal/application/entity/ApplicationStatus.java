package com.jobportal.application.entity;

import java.util.Set;

public enum ApplicationStatus {
    APPLIED,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    OFFERED,
    REJECTED;

    /**
     * Valid transitions: only these are permitted by the state machine.
     */
    public Set<ApplicationStatus> validNextStatuses() {
        return switch (this) {
            case APPLIED -> Set.of(SHORTLISTED, REJECTED);
            case SHORTLISTED -> Set.of(INTERVIEW_SCHEDULED, REJECTED);
            case INTERVIEW_SCHEDULED -> Set.of(OFFERED, REJECTED);
            case OFFERED -> Set.of(REJECTED);
            case REJECTED -> Set.of(); // terminal state
        };
    }

    public boolean canTransitionTo(ApplicationStatus next) {
        return validNextStatuses().contains(next);
    }
}
