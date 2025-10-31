package com.tsl.ticket_booking.app.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MovieResponseDTO {
	    private Long id;
	    private String title;
	    private String description;
	    private String genre;
	    private Integer durationMinutes;
}
