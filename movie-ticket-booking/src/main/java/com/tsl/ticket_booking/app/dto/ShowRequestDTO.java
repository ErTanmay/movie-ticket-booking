package com.tsl.ticket_booking.app.dto;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShowRequestDTO {
	    @NotNull(message = "Movie ID is required")
	    private Long movieId;
	    
	    @NotNull(message = "Show time is required")
	    @Future(message = "Show time must be in the future")
	    private LocalDateTime showTime;
	    
	    @NotNull(message = "Total seats is required")
	    @Positive(message = "Total seats must be positive")
	    private Integer totalSeats;
	    
	    @NotNull(message = "Price per seat is required")
	    @Positive(message = "Price per seat must be positive")
	    private BigDecimal pricePerSeat;
}
