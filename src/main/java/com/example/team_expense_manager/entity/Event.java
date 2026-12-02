
package com.example.team_expense_manager.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class Event {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "event_name", nullable = false, length = 150)
	private String eventName;

	@Column(name = "description", length = 500)
	private String description;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	// Many-to-Many: Event can contain multiple users
	// User owns this relationship

	@ManyToMany(mappedBy = "events")
	private Set<User> members = new HashSet<>();

	// One-to-Many: One event can contain multiple expenses

	@OneToMany(mappedBy = "event")
	private Set<Expense> expenses = new HashSet<>();

	// Automatically sets creation date and time

	@PrePersist
	public void onCreate() {
		this.createdAt = LocalDateTime.now();
	}
}
