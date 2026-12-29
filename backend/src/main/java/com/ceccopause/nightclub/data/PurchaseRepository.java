package com.ceccopause.nightclub.data;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import com.ceccopause.nightclub.domain.Purchase;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findByUserId(Long userId);

    // The *WithLock queries take a pessimistic write lock, held until the transaction
    // ends: a second caller waits, then reads the committed row. This stops two scanners
    // from accepting the same ticket, and the webhook and success page from completing
    // the same purchase twice. Use them whenever status or validatedAt decides an update.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Purchase p where p.id = :id")
    Optional<Purchase> findByIdWithLock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Purchase p where p.ticketCode = :ticketCode")
    Optional<Purchase> findByTicketCodeWithLock(@Param("ticketCode") String ticketCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Purchase p where p.stripeSessionId = :sessionId")
    Optional<Purchase> findByStripeSessionIdWithLock(@Param("sessionId") String sessionId);

}
