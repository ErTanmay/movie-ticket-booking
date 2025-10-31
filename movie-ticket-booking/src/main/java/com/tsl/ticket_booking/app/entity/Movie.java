package com.tsl.ticket_booking.app.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "movies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movie {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(nullable = false)
	    private String title;
	    
	    @Column(length = 1000)
	    private String description;
	    
	    private String genre;
	    
	    private Integer durationMinutes;
	    
	    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
	    @ToString.Exclude
	    private List<Show> shows;
}
