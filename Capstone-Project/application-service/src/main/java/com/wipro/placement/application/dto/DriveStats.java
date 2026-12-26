package com.wipro.placement.application.dto;

import java.util.List;

// Statistics of one drive: applications, how many reached and cleared each round, offers
public record DriveStats(Integer driveId, String companyName, String jobRole, long totalApplications,
                         long underReview, long inProcess, long selected, long offersPending, long offersAccepted,
                         long offersDeclined, long rejected, long withdrawn, List<RoundStats> rounds) {

    // reached: got to this round; current: in it now; cleared: went past it
    public record RoundStats(Integer roundNo, String name, long reached, long current, long cleared) {
    }
}
