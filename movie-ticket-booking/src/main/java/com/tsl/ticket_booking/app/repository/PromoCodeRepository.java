package com.tsl.ticket_booking.app.repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tsl.ticket_booking.app.entity.PromoCode;

@Repository
public interface PromoCodeRepository extends JpaRepository<PromoCode, Long> {
    
    Optional<PromoCode> findByCode(String code);
    
    @Query("SELECT p FROM PromoCode p WHERE p.code = :code AND p.isActive = true AND p.expiryDate > :currentTime")
    Optional<PromoCode> findValidPromoCode(@Param("code") String code, 
                                           @Param("currentTime") LocalDateTime currentTime);
    
    List<PromoCode> findByIsActiveTrueAndExpiryDateAfter(LocalDateTime currentTime);

}
