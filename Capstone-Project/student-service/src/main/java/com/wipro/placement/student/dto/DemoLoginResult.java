package com.wipro.placement.student.dto;

import java.util.List;

// Result of "Create demo logins": how many accounts were made and a few of them to try
public record DemoLoginResult(int students, int staff, List<String> examples, String message) {
}
