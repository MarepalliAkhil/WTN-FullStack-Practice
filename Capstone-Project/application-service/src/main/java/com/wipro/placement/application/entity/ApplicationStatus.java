package com.wipro.placement.application.entity;

// APPLIED: received, not yet shortlisted. IN_PROCESS: in one of the selection rounds (currentRound).
// SELECTED: cleared every round, offer made. REJECTED and WITHDRAWN are final.
public enum ApplicationStatus {
    APPLIED, IN_PROCESS, SELECTED, REJECTED, WITHDRAWN
}
