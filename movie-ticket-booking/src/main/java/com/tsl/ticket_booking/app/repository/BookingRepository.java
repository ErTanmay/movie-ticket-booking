package com.tsl.ticket_booking.app.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tsl.ticket_booking.app.entity.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByShowId(Long showId);
    
    @Query("SELECT b FROM Booking b JOIN FETCH b.show s JOIN FETCH s.movie WHERE b.user.id = :userId")
    List<Booking> findByUserIdWithDetails(@Param("userId") Long userId);
    
    @Query("SELECT b FROM Booking b JOIN FETCH b.user u JOIN FETCH b.show s JOIN FETCH s.movie")
    List<Booking> findAllWithDetails();
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

}
