package com.tsl.ticket_booking.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tsl.ticket_booking.app.dto.BookingRequestDTO;
import com.tsl.ticket_booking.app.dto.BookingResponseDTO;
import com.tsl.ticket_booking.app.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class BookingController {
	 private final BookingService bookingService;
	    
	    /**
	     * Book tickets for a show with optional promo code.
	     * Uses pessimistic locking to prevent double booking.
	     */
	    @PostMapping
	    public ResponseEntity<BookingResponseDTO> createBooking(
	            @Valid @RequestBody BookingRequestDTO request) {
	        BookingResponseDTO booking = bookingService.createBooking(request);
	        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
	    }
	    
	    /**
	     * Get current user's bookings.
	     */
	    @GetMapping("/my")
	    public ResponseEntity<List<BookingResponseDTO>> getMyBookings() {
	        List<BookingResponseDTO> bookings = bookingService.getMyBookings();
	        return ResponseEntity.ok(bookings);
	    }
}
