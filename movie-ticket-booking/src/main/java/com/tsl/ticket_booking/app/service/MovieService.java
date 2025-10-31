package com.tsl.ticket_booking.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tsl.ticket_booking.app.dto.MovieRequestDTO;
import com.tsl.ticket_booking.app.dto.MovieResponseDTO;
import com.tsl.ticket_booking.app.entity.Movie;
import com.tsl.ticket_booking.app.exception.ResourceNotFoundException;
import com.tsl.ticket_booking.app.repository.MovieRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovieService {
private final MovieRepository movieRepository;
    
    @Transactional
    public MovieResponseDTO createMovie(MovieRequestDTO request) {
        Movie movie = Movie.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .genre(request.getGenre())
                .durationMinutes(request.getDurationMinutes())
                .build();
        
        Movie savedMovie = movieRepository.save(movie);
        return mapToResponseDTO(savedMovie);
    }
    
    @Transactional
    public MovieResponseDTO updateMovie(Long id, MovieRequestDTO request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setGenre(request.getGenre());
        movie.setDurationMinutes(request.getDurationMinutes());
        
        Movie updatedMovie = movieRepository.save(movie);
        return mapToResponseDTO(updatedMovie);
    }
    
    @Transactional
    public void deleteMovie(Long id) {
        if (!movieRepository.existsById(id)) {
            throw new ResourceNotFoundException("Movie not found with id: " + id);
        }
        movieRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public MovieResponseDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return mapToResponseDTO(movie);
    }
    
    @Transactional(readOnly = true)
    public List<MovieResponseDTO> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<MovieResponseDTO> searchMovies(String keyword) {
        List<Movie> movies = keyword != null && !keyword.isEmpty() 
                ? movieRepository.searchMovies(keyword)
                : movieRepository.findAll();
        
        return movies.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    private MovieResponseDTO mapToResponseDTO(Movie movie) {
        return MovieResponseDTO.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .genre(movie.getGenre())
                .durationMinutes(movie.getDurationMinutes())
                .build();
    }
}
