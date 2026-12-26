package com.wipro.placement.application.dto;

// One line of the eligibility checklist the student sees, for example
//   criterion "CGPA", required "6.5 or more", yours "8.4", met true
public record EligibilityCheck(String criterion, String required, String yours, boolean met, String reason) {
}
