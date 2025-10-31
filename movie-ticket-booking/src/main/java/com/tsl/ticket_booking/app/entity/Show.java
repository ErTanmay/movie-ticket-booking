package com.tsl.ticket_booking.app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "shows")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "movie_id", nullable = false)
	    private Movie movie;
	    
	    @Column(nullable = false)
	    private LocalDateTime showTime;
	    
	    @Column(nullable = false)
	    private Integer totalSeats;
	    
	    @Column(nullable = false)
	    private Integer availableSeats;
	    
	    @Column(nullable = false)
	    private BigDecimal pricePerSeat;
	    
	    @Version
	    private Long version; // For optimistic locking
	    
	    @OneToMany(mappedBy = "show", cascade = CascadeType.ALL)
	    @ToString.Exclude
	    private List<Booking> bookings;
}
