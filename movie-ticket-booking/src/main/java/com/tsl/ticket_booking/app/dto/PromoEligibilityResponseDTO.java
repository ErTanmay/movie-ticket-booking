package com.tsl.ticket_booking.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PromoEligibilityResponseDTO {
	private boolean eligible;
    private long totalBookings;
    private BigDecimal totalSpent;
    private String message;
}
