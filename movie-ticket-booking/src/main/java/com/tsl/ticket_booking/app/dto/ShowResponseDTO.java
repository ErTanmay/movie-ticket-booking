package com.tsl.ticket_booking.app.dto;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ShowResponseDTO {
	    private Long id;
	    private Long movieId;
	    private String movieTitle;
	    private LocalDateTime showTime;
	    private Integer totalSeats;
	    private Integer availableSeats;
	    private BigDecimal pricePerSeat;
}
