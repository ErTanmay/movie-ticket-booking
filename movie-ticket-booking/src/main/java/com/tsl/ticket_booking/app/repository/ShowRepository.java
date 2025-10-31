package com.tsl.ticket_booking.app.repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tsl.ticket_booking.app.entity.Show;

import jakarta.persistence.LockModeType;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    
    List<Show> findByMovieId(Long movieId);
    
    List<Show> findByShowTimeBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.showTime > :currentTime")
    List<Show> findUpcomingShowsByMovieId(@Param("movieId") Long movieId, 
                                           @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * Pessimistic write lock for concurrent booking operations.
     * This prevents double booking by locking the row during the transaction.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Show s WHERE s.id = :id")
    Optional<Show> findByIdForUpdate(@Param("id") Long id);

}
