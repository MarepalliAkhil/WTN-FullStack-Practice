package com.wipro.placement.student.dto;

import java.util.List;

// Who an e-mail will go to, shown before the ADMIN presses Send
public record MailPreview(String audience, int recipients, int testAddresses, List<String> sample,
                          boolean mailOn, String offReason, int maxRecipients) {
}
