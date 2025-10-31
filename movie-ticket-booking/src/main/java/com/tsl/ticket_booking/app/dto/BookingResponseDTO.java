package com.tsl.ticket_booking.app.dto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponseDTO {
		private Long id;
	    private Long userId;
	    private String username;
	    private Long showId;
	    private String movieTitle;
	    private LocalDateTime showTime;
	    private Integer seatsBooked;
	    private BigDecimal totalAmount;
	    private String promoCodeUsed;
	    private LocalDateTime bookingTime;
}
