package com.tsl.ticket_booking.app.service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tsl.ticket_booking.app.dto.ShowRequestDTO;
import com.tsl.ticket_booking.app.dto.ShowResponseDTO;
import com.tsl.ticket_booking.app.entity.Movie;
import com.tsl.ticket_booking.app.entity.Show;
import com.tsl.ticket_booking.app.exception.ResourceNotFoundException;
import com.tsl.ticket_booking.app.repository.MovieRepository;
import com.tsl.ticket_booking.app.repository.ShowRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShowService {
    
    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    
    @Transactional
    public ShowResponseDTO createShow(ShowRequestDTO request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + request.getMovieId()));
        
        Show show = Show.builder()
                .movie(movie)
                .showTime(request.getShowTime())
                .totalSeats(request.getTotalSeats())
                .availableSeats(request.getTotalSeats())
                .pricePerSeat(request.getPricePerSeat())
                .build();
        
        Show savedShow = showRepository.save(show);
        return mapToResponseDTO(savedShow);
    }
    
    @Transactional
    public ShowResponseDTO updateShow(Long id, ShowRequestDTO request) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + id));
        
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + request.getMovieId()));
        
        show.setMovie(movie);
        show.setShowTime(request.getShowTime());
        show.setTotalSeats(request.getTotalSeats());
        show.setPricePerSeat(request.getPricePerSeat());
        
        Show updatedShow = showRepository.save(show);
        return mapToResponseDTO(updatedShow);
    }
    
    @Transactional
    public void deleteShow(Long id) {
        if (!showRepository.existsById(id)) {
            throw new ResourceNotFoundException("Show not found with id: " + id);
        }
        showRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public List<ShowResponseDTO> getShowsByMovieId(Long movieId) {
        LocalDateTime now = LocalDateTime.now();
        return showRepository.findUpcomingShowsByMovieId(movieId, now).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    private ShowResponseDTO mapToResponseDTO(Show show) {
        return ShowResponseDTO.builder()
                .id(show.getId())
                .movieId(show.getMovie().getId())
                .movieTitle(show.getMovie().getTitle())
                .showTime(show.getShowTime())
                .totalSeats(show.getTotalSeats())
                .availableSeats(show.getAvailableSeats())
                .pricePerSeat(show.getPricePerSeat())
                .build();
    }
}

