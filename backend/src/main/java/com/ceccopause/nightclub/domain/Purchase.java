package com.ceccopause.nightclub.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id", callSuper = false)
@ToString(exclude = { "user", "ticket", "qrCode", "ticketCode" })
public class Purchase extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PurchaseStatus status = PurchaseStatus.PENDING;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Column(name = "total_amount")
    @NotNull
    private BigDecimal totalAmount;

    @NotNull
    private Integer quantity;

    @NotNull
    private String currency;

    // Payment confirmed. Unrelated to validatedAt, which records the entrance.
    private Boolean verified = false;

    private String stripeSessionId;
    private String stripePaymentIntentId;

    @Column(name = "qr_code", columnDefinition = "TEXT")
    private String qrCode;

    // Random, unguessable value: the only thing encoded in the QR code.
    // Null until the purchase is paid and the QR code generated.
    @Column(name = "ticket_code", unique = true, length = 36)
    private String ticketCode;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

}
