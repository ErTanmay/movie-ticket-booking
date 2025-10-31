package com.tsl.ticket_booking.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tsl.ticket_booking.app.dto.MovieResponseDTO;
import com.tsl.ticket_booking.app.dto.ShowResponseDTO;
import com.tsl.ticket_booking.app.service.MovieService;
import com.tsl.ticket_booking.app.service.ShowService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {
	    
	    private final MovieService movieService;
	    private final ShowService showService;
	    
	    /**
	     * Search movies by keyword (public access).
	     */
	    @GetMapping
	    public ResponseEntity<List<MovieResponseDTO>> searchMovies(
	            @RequestParam(required = false) String keyword) {
	        List<MovieResponseDTO> movies = movieService.searchMovies(keyword);
	        return ResponseEntity.ok(movies);
	    }
	    
	    /**
	     * Get movie by ID (public access).
	     */
	    @GetMapping("/{id}")
	    public ResponseEntity<MovieResponseDTO> getMovieById(@PathVariable Long id) {
	        MovieResponseDTO movie = movieService.getMovieById(id);
	        return ResponseEntity.ok(movie);
	    }
	    
	    /**
	     * Get all shows for a movie (public access).
	     */
	    @GetMapping("/{id}/shows")
	    public ResponseEntity<List<ShowResponseDTO>> getShowsByMovieId(@PathVariable Long id) {
	        List<ShowResponseDTO> shows = showService.getShowsByMovieId(id);
	        return ResponseEntity.ok(shows);
	    }
}
