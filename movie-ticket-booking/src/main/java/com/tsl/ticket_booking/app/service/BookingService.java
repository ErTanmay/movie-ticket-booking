package com.tsl.ticket_booking.app.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.tsl.ticket_booking.app.dto.BookingRequestDTO;
import com.tsl.ticket_booking.app.dto.BookingResponseDTO;
import com.tsl.ticket_booking.app.dto.PromoEligibilityResponseDTO;
import com.tsl.ticket_booking.app.entity.Booking;
import com.tsl.ticket_booking.app.entity.PromoCode;
import com.tsl.ticket_booking.app.entity.PromoType;
import com.tsl.ticket_booking.app.entity.Show;
import com.tsl.ticket_booking.app.entity.User;
import com.tsl.ticket_booking.app.exception.InsufficientSeatsException;
import com.tsl.ticket_booking.app.exception.InvalidPromoCodeException;
import com.tsl.ticket_booking.app.exception.ResourceNotFoundException;
import com.tsl.ticket_booking.app.repository.BookingRepository;
import com.tsl.ticket_booking.app.repository.PromoCodeRepository;
import com.tsl.ticket_booking.app.repository.ShowRepository;
import com.tsl.ticket_booking.app.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class BookingService {

	    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
	    private final BookingRepository bookingRepository;
	    private final ShowRepository showRepository;
	    private final UserRepository userRepository;
	    private final PromoCodeRepository promoCodeRepository;
	    
	    // Eligibility thresholds
	    private static final long MIN_BOOKINGS_FOR_PROMO = 5;
	    private static final BigDecimal MIN_SPENT_FOR_PROMO = new BigDecimal("1500");
	    private static final BigDecimal FLAT_DISCOUNT_AMOUNT = new BigDecimal("250");
	    
	    /**
	     * Creates a new booking with concurrency safety using pessimistic locking.
	     * SERIALIZABLE isolation ensures no phantom reads during the transaction.
	     */
	    @Transactional(isolation = Isolation.SERIALIZABLE)
	    public BookingResponseDTO createBooking(BookingRequestDTO request) {
	        log.info("Creating booking for show {} with {} seats", request.getShowId(), request.getSeatsToBook());
	        
	        // Get current authenticated user
	        User user = getCurrentUser();
	        
	        // Acquire pessimistic write lock on the show to prevent concurrent modifications
	        Show show = showRepository.findByIdForUpdate(request.getShowId())
	                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id: " + request.getShowId()));
	        
	        // Check seat availability
	        if (show.getAvailableSeats() < request.getSeatsToBook()) {
	            throw new InsufficientSeatsException(
	                    String.format("Not enough seats available. Requested: %d, Available: %d", 
	                            request.getSeatsToBook(), show.getAvailableSeats()));
	        }
	        
	        // Calculate amount
	        BigDecimal baseAmount = show.getPricePerSeat().multiply(new BigDecimal(request.getSeatsToBook()));
	        BigDecimal finalAmount = baseAmount;
	        PromoCode promoCode = null;
	        
	        // Apply promo code if provided
	        if (request.getPromoCode() != null && !request.getPromoCode().isEmpty()) {
	            promoCode = validateAndGetPromoCode(request.getPromoCode(), user);
	            finalAmount = applyPromoCode(promoCode, request.getSeatsToBook(), baseAmount, show.getPricePerSeat());
	            log.info("Promo code {} applied. Original: {}, Final: {}", 
	                    promoCode.getCode(), baseAmount, finalAmount);
	        }
	        
	        // Update available seats
	        show.setAvailableSeats(show.getAvailableSeats() - request.getSeatsToBook());
	        showRepository.save(show);
	        
	        // Create booking
	        Booking booking = Booking.builder()
	                .user(user)
	                .show(show)
	                .seatsBooked(request.getSeatsToBook())
	                .totalAmount(finalAmount)
	                .promoCode(promoCode)
	                .bookingTime(LocalDateTime.now())
	                .build();
	        
	        Booking savedBooking = bookingRepository.save(booking);
	        
	        // Update user's total spent
	        user.setTotalSpent(user.getTotalSpent().add(finalAmount));
	        userRepository.save(user);
	        
	        log.info("Booking created successfully. ID: {}, Amount: {}", savedBooking.getId(), finalAmount);
	        
	        return mapToResponseDTO(savedBooking);
	    }
	    
	    /**
	     * Validates promo code and checks user eligibility.
	     */
	    private PromoCode validateAndGetPromoCode(String code, User user) {
	        PromoCode promoCode = promoCodeRepository.findValidPromoCode(code, LocalDateTime.now())
	                .orElseThrow(() -> new InvalidPromoCodeException("Invalid or expired promo code: " + code));
	        
	        // Check user eligibility
	        if (!isUserEligibleForPromo(user)) {
	            throw new InvalidPromoCodeException(
	                    "User not eligible for promo. Need >5 bookings OR >1500 spent");
	        }
	        
	        return promoCode;
	    }
	    
	    /**
	     * Applies promo code discount based on type.
	     * FREE_SEAT: One seat free (deduct one seat price)
	     * FLAT_DISCOUNT: Flat 250 discount
	     */
	    private BigDecimal applyPromoCode(PromoCode promoCode, int seatsBooked, 
	                                      BigDecimal baseAmount, BigDecimal pricePerSeat) {
	        BigDecimal discount;
	        
	        if (promoCode.getType() == PromoType.FREE_SEAT) {
	            // One free seat
	            discount = pricePerSeat;
	        } else if (promoCode.getType() == PromoType.FLAT_DISCOUNT) {
	            // Flat 250 discount
	            discount = FLAT_DISCOUNT_AMOUNT;
	        } else {
	            discount = BigDecimal.ZERO;
	        }
	        
	        // Ensure final amount is not negative
	        BigDecimal finalAmount = baseAmount.subtract(discount);
	        return finalAmount.max(BigDecimal.ZERO);
	    }
	    
	    /**
	     * Checks if user is eligible for promotions.
	     * Eligibility: >5 bookings OR >1500 spent
	     */
	    private boolean isUserEligibleForPromo(User user) {
	        long bookingCount = bookingRepository.countByUserId(user.getId());
	        BigDecimal totalSpent = user.getTotalSpent();
	        
	        return bookingCount > MIN_BOOKINGS_FOR_PROMO || 
	               totalSpent.compareTo(MIN_SPENT_FOR_PROMO) > 0;
	    }
	    
	    /**
	     * Returns user's promo eligibility status.
	     */
	    @Transactional(readOnly = true)
	    public PromoEligibilityResponseDTO checkPromoEligibility() {
	        User user = getCurrentUser();
	        long bookingCount = bookingRepository.countByUserId(user.getId());
	        BigDecimal totalSpent = user.getTotalSpent();
	        boolean eligible = isUserEligibleForPromo(user);
	        
	        String message = eligible 
	                ? "You are eligible for promo codes!"
	                : String.format("Not eligible. Need >%d bookings OR >%s spent", 
	                        MIN_BOOKINGS_FOR_PROMO, MIN_SPENT_FOR_PROMO);
	        
	        return PromoEligibilityResponseDTO.builder()
	                .eligible(eligible)
	                .totalBookings(bookingCount)
	                .totalSpent(totalSpent)
	                .message(message)
	                .build();
	    }
	    
	    /**
	     * Gets current user's bookings.
	     */
	    @Transactional(readOnly = true)
	    public List<BookingResponseDTO> getMyBookings() {
	        User user = getCurrentUser();
	        return bookingRepository.findByUserIdWithDetails(user.getId()).stream()
	                .map(this::mapToResponseDTO)
	                .collect(Collectors.toList());
	    }
	    
	    /**
	     * Admin only: Get all bookings.
	     */
	    @Transactional(readOnly = true)
	    public List<BookingResponseDTO> getAllBookings() {
	        return bookingRepository.findAllWithDetails().stream()
	                .map(this::mapToResponseDTO)
	                .collect(Collectors.toList());
	    }
	    
	    /**
	     * Gets currently authenticated user from security context.
	     */
	    private User getCurrentUser() {
	        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
	        String username = authentication.getName();
	        return userRepository.findByUsername(username)
	                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
	    }
	    
	    private BookingResponseDTO mapToResponseDTO(Booking booking) {
	        return BookingResponseDTO.builder()
	                .id(booking.getId())
	                .userId(booking.getUser().getId())
	                .username(booking.getUser().getUsername())
	                .showId(booking.getShow().getId())
	                .movieTitle(booking.getShow().getMovie().getTitle())
	                .showTime(booking.getShow().getShowTime())
	                .seatsBooked(booking.getSeatsBooked())
	                .totalAmount(booking.getTotalAmount())
	                .promoCodeUsed(booking.getPromoCode() != null ? booking.getPromoCode().getCode() : null)
	                .bookingTime(booking.getBookingTime())
	                .build();
	    }

}
