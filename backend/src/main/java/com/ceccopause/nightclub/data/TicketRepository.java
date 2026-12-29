package com.ceccopause.nightclub.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ceccopause.nightclub.domain.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByEventId(Long eventId);

    // Atomic check-and-decrement: concurrent purchases cannot oversell a ticket.
    // Returns 0 when there is not enough stock.
    // Bypasses loaded entities: a Ticket already in memory keeps its old quantity.
    @Modifying
    @Query("""
            update Ticket t set t.availableQuantity = t.availableQuantity - :quantity
            where t.id = :id and t.availableQuantity >= :quantity""")
    int decrementAvailableQuantity(@Param("id") Long id, @Param("quantity") int quantity);

}
