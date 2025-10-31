package com.tsl.ticket_booking.app.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class MovieRequestDTO {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    private String genre;
    
    @Positive(message = "Duration must be positive")
    private Integer durationMinutes;
}
