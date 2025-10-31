package com.tsl.ticket_booking.app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tsl.ticket_booking.app.dto.AuthRequestDTO;
import com.tsl.ticket_booking.app.dto.AuthResponseDTO;
import com.tsl.ticket_booking.app.dto.RegisterRequestDTO;
import com.tsl.ticket_booking.app.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

	    private final AuthService authService;

		@PostMapping("/register")
	    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
	        AuthResponseDTO response = authService.register(request);
	        return ResponseEntity.status(HttpStatus.CREATED).body(response);
	    }
	    
	    /**
	     * Login and get JWT token.
	     */
	    @PostMapping("/login")
	    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
	        AuthResponseDTO response = authService.login(request);
	        return ResponseEntity.ok(response);
	    }
	}

