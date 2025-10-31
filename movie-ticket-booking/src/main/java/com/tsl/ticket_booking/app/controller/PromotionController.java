package com.tsl.ticket_booking.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tsl.ticket_booking.app.dto.PromoEligibilityResponseDTO;
import com.tsl.ticket_booking.app.service.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/promotions")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class PromotionController {
	   
    private final BookingService bookingService;
    
    /**
     * Check if current user is eligible for promotions.
     * Eligibility: >5 bookings OR >1500 spent
     */
    @GetMapping("/eligible")
    public ResponseEntity<PromoEligibilityResponseDTO> checkEligibility() {
        PromoEligibilityResponseDTO eligibility = bookingService.checkPromoEligibility();
        return ResponseEntity.ok(eligibility);
    }
}
