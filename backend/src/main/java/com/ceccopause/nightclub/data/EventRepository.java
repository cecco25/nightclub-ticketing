package com.ceccopause.nightclub.data;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ceccopause.nightclub.domain.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

}
