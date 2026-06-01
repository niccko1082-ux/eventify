package org.eventify.dto;

import java.time.LocalDate;

public record EventSummaryDTO(Long id, String eventName, LocalDate date, String siteName, String city) {
}
