package com.tsl.ticket_booking.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tsl.ticket_booking.app.dto.BookingResponseDTO;
import com.tsl.ticket_booking.app.dto.MovieRequestDTO;
import com.tsl.ticket_booking.app.dto.MovieResponseDTO;
import com.tsl.ticket_booking.app.dto.ShowRequestDTO;
import com.tsl.ticket_booking.app.dto.ShowResponseDTO;
import com.tsl.ticket_booking.app.service.BookingService;
import com.tsl.ticket_booking.app.service.MovieService;
import com.tsl.ticket_booking.app.service.ShowService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {
	private final MovieService movieService;
    private final ShowService showService;
    private final BookingService bookingService;
    
    // ============ Movie Management ============
    
    @PostMapping("/movies")
    public ResponseEntity<MovieResponseDTO> createMovie(@Valid @RequestBody MovieRequestDTO request) {
        MovieResponseDTO movie = movieService.createMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(movie);
    }
    
    @PutMapping("/movies/{id}")
    public ResponseEntity<MovieResponseDTO> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequestDTO request) {
        MovieResponseDTO movie = movieService.updateMovie(id, request);
        return ResponseEntity.ok(movie);
    }
    
    @DeleteMapping("/movies/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/movies")
    public ResponseEntity<List<MovieResponseDTO>> getAllMovies() {
        List<MovieResponseDTO> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    // ============ Show Management ============
    
    @PostMapping("/shows")
    public ResponseEntity<ShowResponseDTO> createShow(@Valid @RequestBody ShowRequestDTO request) {
        ShowResponseDTO show = showService.createShow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(show);
    }
    
    @PutMapping("/shows/{id}")
    public ResponseEntity<ShowResponseDTO> updateShow(
            @PathVariable Long id,
            @Valid @RequestBody ShowRequestDTO request) {
        ShowResponseDTO show = showService.updateShow(id, request);
        return ResponseEntity.ok(show);
    }
    
    @DeleteMapping("/shows/{id}")
    public ResponseEntity<Void> deleteShow(@PathVariable Long id) {
        showService.deleteShow(id);
        return ResponseEntity.noContent().build();
    }
    
    // ============ Booking Management ============
    
    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings() {
        List<BookingResponseDTO> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }
}
