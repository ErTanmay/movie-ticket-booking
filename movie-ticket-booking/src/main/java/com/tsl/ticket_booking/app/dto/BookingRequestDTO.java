package com.tsl.ticket_booking.app.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BookingRequestDTO {
		@NotNull(message = "Show ID is required")
	    private Long showId;
	    
	    @NotNull(message = "Number of seats is required")
	    @Positive(message = "Number of seats must be positive")
	    private Integer seatsToBook;
	    
	    private String promoCode; // Optional
}
