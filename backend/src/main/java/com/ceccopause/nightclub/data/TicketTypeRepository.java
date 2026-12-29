package com.ceccopause.nightclub.data;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ceccopause.nightclub.domain.TicketType;

public interface TicketTypeRepository extends JpaRepository<TicketType, Long> {

}
