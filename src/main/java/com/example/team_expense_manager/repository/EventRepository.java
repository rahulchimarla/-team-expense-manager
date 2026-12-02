package com.example.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.team_expense_manager.entity.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

    // Find events using event name
    List<Event> findByEventName(String eventName);

    // Search events containing a particular word
    List<Event> findByEventNameContainingIgnoreCase(String keyword);
}