package com.ceccopause.nightclub.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ceccopause.nightclub.data.PurchaseRepository;
import com.ceccopause.nightclub.data.TicketRepository;
import com.ceccopause.nightclub.data.UserRepository;
import com.ceccopause.nightclub.domain.Purchase;
import com.ceccopause.nightclub.domain.PurchaseStatus;
import com.ceccopause.nightclub.domain.Role;
import com.ceccopause.nightclub.domain.Ticket;
import com.ceccopause.nightclub.domain.User;
import com.ceccopause.nightclub.messaging.event.PurchaseConfirmedEvent;
import com.ceccopause.nightclub.messaging.event.TicketValidatedEvent;
import com.ceccopause.nightclub.messaging.publisher.PurchaseEventPublisher;
import com.ceccopause.nightclub.messaging.publisher.TicketValidationPublisher;
import com.ceccopause.nightclub.web.dto.request.CheckoutRequest;
import com.ceccopause.nightclub.web.dto.request.PurchaseRequest;
import com.ceccopause.nightclub.web.dto.response.CheckoutResponse;
import com.ceccopause.nightclub.web.dto.response.PurchaseResponse;
import com.ceccopause.nightclub.web.dto.response.ValidateTicketResponse;
import com.ceccopause.nightclub.web.exception.AlreadyValidatedException;
import com.ceccopause.nightclub.web.exception.PaymentException;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class PurchaseService {

        private static final Logger logger = LoggerFactory.getLogger(PurchaseService.class);

        private final PurchaseRepository purchaseRepository;
        private final UserRepository userRepository;
        private final TicketRepository ticketRepository;
        private final PurchaseEventPublisher purchaseEventPublisher;
        private final TicketValidationPublisher ticketValidationPublisher;

        @Value("${spring.application.url}")
        private String appUrl;

        public PurchaseService(PurchaseRepository purchaseRepository, UserRepository userRepository,
                        TicketRepository ticketRepository, PurchaseEventPublisher purchaseEventPublisher,
                        TicketValidationPublisher ticketValidationPublisher) {
                this.purchaseRepository = purchaseRepository;
                this.userRepository = userRepository;
                this.ticketRepository = ticketRepository;
                this.purchaseEventPublisher = purchaseEventPublisher;
                this.ticketValidationPublisher = ticketValidationPublisher;
        }

        public List<PurchaseResponse> findAll() {
                logger.info("Fetching all purchases");

                return purchaseRepository.findAll().stream()
                                .map(this::toResponse)
                                .toList();
        }

        public PurchaseResponse findById(Long id, User requester) {
                logger.info("Fetching purchase with id {}", id);

                return toResponse(findAccessible(id, requester));
        }

        @Transactional
        public PurchaseResponse create(PurchaseRequest request) {
                logger.info("Creating purchase for user id {} and ticket id {}", request.userId(), request.ticketId());

                Purchase purchase = new Purchase();
                purchase.setCurrency(request.currency());
                purchase.setUser(userRepository.findById(request.userId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "User not found with id: " + request.userId())));
                Ticket ticket = ticketRepository.findById(request.ticketId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Ticket not found with id: " + request.ticketId()));
                purchase.setTicket(ticket);
                purchase.setQuantity(1);
                purchase.setTotalAmount(ticket.getPrice());

                return toResponse(purchaseRepository.save(purchase));
        }

        @Transactional
        public void delete(Long id) {
                logger.info("Deleting purchase with id {}", id);

                Purchase purchase = purchaseRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Purchase not found with id: " + id));

                purchaseRepository.delete(purchase);
        }

        @Transactional
        public CheckoutResponse createCheckoutSession(CheckoutRequest req, Long userId) {
                Ticket ticket = ticketRepository.findById(req.ticketId())
                                .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));

                LocalDateTime now = LocalDateTime.now();
                boolean notStarted = ticket.getStartSaleDate() != null && now.isBefore(ticket.getStartSaleDate());
                if (notStarted || now.isAfter(ticket.getEndSaleDate())) {
                        throw new IllegalStateException("Ticket is not on sale");
                }

                if (ticket.getAvailableQuantity() < 1) {
                        throw new IllegalStateException("Not enough tickets available");
                }

                String successUrl = appUrl + "/checkout/success?session_id={CHECKOUT_SESSION_ID}";
                String cancelUrl = appUrl + "/checkout/cancel?session_id={CHECKOUT_SESSION_ID}";

                long unitAmount = ticket.getPrice()
                                .multiply(BigDecimal.valueOf(100))
                                .longValue();

                SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData
                                .builder()
                                .setName(ticket.getEvent().getName())
                                .setDescription(ticket.getEvent().getDescription())
                                .build();

                SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("eur")
                                .setUnitAmount(unitAmount)
                                .setProductData(productData)
                                .build();

                SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                                .setQuantity(1L)
                                .setPriceData(priceData)
                                .build();

                SessionCreateParams params = SessionCreateParams.builder()
                                .setMode(SessionCreateParams.Mode.PAYMENT)
                                .setSuccessUrl(successUrl)
                                .setCancelUrl(cancelUrl)
                                .addLineItem(lineItem)
                                .putMetadata("ticketId", ticket.getId().toString())
                                .putMetadata("userId", userId.toString())
                                .putMetadata("quantity", "1")
                                .build();

                try {
                        Session session = Session.create(params);

                        // Save a PENDING purchase immediately
                        Purchase purchase = new Purchase();
                        purchase.setTicket(ticket);
                        purchase.setQuantity(1);
                        purchase.setTotalAmount(ticket.getPrice());
                        purchase.setUser(userRepository.getReferenceById(userId));
                        purchase.setCurrency("eur");
                        purchase.setStripeSessionId(session.getId());
                        purchase.setStatus(PurchaseStatus.PENDING);
                        purchaseRepository.save(purchase);

                        return new CheckoutResponse(session.getUrl(), session.getId());

                } catch (StripeException e) {
                        throw new PaymentException("Stripe session creation failed", e);
                }
        }

        /**
         * Completes the purchase of a session received from Stripe, ignoring it if unpaid.
         * Does not check who is asking: call it only with a session taken from a webhook
         * whose signature has been verified.
         */
        @Transactional
        public void confirmCheckout(Session session) {
                logger.info("Confirming checkout for Stripe session {}", session.getId());

                if (!isPaid(session)) {
                        logger.info("Stripe session {} is not paid yet", session.getId());
                        return;
                }

                completePurchase(findBySessionWithLock(session.getId()));
        }

        /**
         * Completes a purchase when the customer returns from Stripe. The browser is not
         * trusted, so ownership is checked and the payment status is read from Stripe.
         *
         * @throws IllegalStateException if the session has not been paid
         */
        @Transactional
        public void confirmCheckoutBySession(String sessionId, User requester) {
                logger.info("Confirming checkout for Stripe session {}", sessionId);

                Purchase purchase = findBySessionWithLock(sessionId);
                requireAccess(purchase, requester);

                if (purchase.getStatus() == PurchaseStatus.COMPLETED) {
                        return;
                }

                try {
                        if (!isPaid(Session.retrieve(sessionId))) {
                                throw new IllegalStateException("Payment not completed");
                        }
                } catch (StripeException e) {
                        throw new PaymentException("Stripe session retrieval failed", e);
                }

                completePurchase(purchase);
        }

        // Not getStatus(): a "complete" session only means that the checkout form was
        // submitted.
        private static boolean isPaid(Session session) {
                return "paid".equals(session.getPaymentStatus());
        }

        // The purchase must be locked by the caller, so that the webhook and the
        // success page cannot both complete it.
        private void completePurchase(Purchase purchase) {
                if (purchase.getStatus() == PurchaseStatus.COMPLETED) {
                        logger.info("Purchase {} is already completed", purchase.getId());
                        return;
                }

                Ticket ticket = purchase.getTicket();
                if (ticketRepository.decrementAvailableQuantity(ticket.getId(), purchase.getQuantity()) == 0) {
                        throw new IllegalStateException(
                                        "Insufficient ticket inventory for ticket id " + ticket.getId());
                }

                purchase.setStatus(PurchaseStatus.COMPLETED);
                purchase.setPaymentDate(LocalDateTime.now());
                purchase.setVerified(true);

                purchaseEventPublisher.publishPurchaseConfirmed(new PurchaseConfirmedEvent(
                                purchase.getId(),
                                purchase.getUser().getId(),
                                purchase.getUser().getEmail(),
                                ticket.getEvent().getName(),
                                purchase.getTotalAmount(),
                                purchase.getCurrency(),
                                purchase.getPaymentDate()));
        }

        @Transactional
        public void cancelCheckout(String sessionId, User requester) {
                logger.info("Cancelling checkout for Stripe session {}", sessionId);

                Purchase purchase = findBySessionWithLock(sessionId);
                requireAccess(purchase, requester);

                if (purchase.getStatus() == PurchaseStatus.PENDING) {
                        purchase.setStatus(PurchaseStatus.CANCELLED);
                }
        }

        public List<PurchaseResponse> findByUserId(Long userId) {
                logger.info("Fetching purchases for user id {}", userId);

                return purchaseRepository.findByUserId(userId).stream()
                                .map(this::toResponse)
                                .toList();
        }

        @Transactional
        public void markReadyWithQR(Long purchaseId) {
                // The lock waits for the confirming transaction to commit, so this never
                // works on (and writes back) a stale PENDING purchase.
                Purchase purchase = purchaseRepository.findByIdWithLock(purchaseId)
                                .orElseThrow(() -> new EntityNotFoundException("Purchase not found: " + purchaseId));
                if (purchase.getStatus() != PurchaseStatus.COMPLETED) {
                        logger.warn("Purchase {} is not completed, QR code not generated", purchaseId);
                        return;
                }
                if (purchase.getQrCode() != null) return;
                try {
                        String ticketCode = UUID.randomUUID().toString();
                        QRCodeWriter writer = new QRCodeWriter();
                        BitMatrix matrix = writer.encode(ticketCode, BarcodeFormat.QR_CODE, 300, 300);
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        MatrixToImageWriter.writeToStream(matrix, "PNG", out);
                        String base64 = "data:image/png;base64,"
                                        + Base64.getEncoder().encodeToString(out.toByteArray());
                        purchase.setTicketCode(ticketCode);
                        purchase.setQrCode(base64);
                } catch (WriterException | IOException e) {
                        logger.error("Failed to generate QR code for purchase {}", purchaseId, e);
                }
        }

        @Transactional
        public void markValidated(Long purchaseId) {
                Purchase purchase = purchaseRepository.findByIdWithLock(purchaseId)
                                .orElseThrow(() -> new EntityNotFoundException("Purchase not found: " + purchaseId));
                // Normally already set by validate(): keep the original entrance time.
                if (purchase.getValidatedAt() == null) {
                        purchase.setValidatedAt(LocalDateTime.now());
                }
                logger.info("Purchase {} marked as validated at entrance", purchaseId);
        }

        @Transactional
        public void validatePurchase(Long purchaseId) {
                validate(purchaseRepository.findByIdWithLock(purchaseId)
                                .orElseThrow(() -> new EntityNotFoundException("Purchase not found: " + purchaseId)));
        }

        @Transactional
        public ValidateTicketResponse validateByCode(String ticketCode) {
                Purchase purchase = purchaseRepository.findByTicketCodeWithLock(ticketCode)
                                .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
                validate(purchase);

                Ticket ticket = purchase.getTicket();
                return new ValidateTicketResponse(ticket.getEvent().getName(), ticket.getTicketType().getName());
        }

        // The purchase must be locked by the caller. If a second scanner arrives while
        // the first is still in transaction, it waits for the commit, then sees
        // validatedAt != null and gets a 409.
        private void validate(Purchase purchase) {
                if (purchase.getStatus() != PurchaseStatus.COMPLETED) {
                        throw new IllegalStateException("Purchase is not completed");
                }
                if (purchase.getValidatedAt() != null) {
                        throw new AlreadyValidatedException("Ticket already validated at " + purchase.getValidatedAt());
                }

                purchase.setValidatedAt(LocalDateTime.now());

                TicketValidatedEvent event = new TicketValidatedEvent(
                                purchase.getId(),
                                purchase.getUser() != null ? purchase.getUser().getId() : null,
                                purchase.getTicket() != null && purchase.getTicket().getEvent() != null
                                                ? purchase.getTicket().getEvent().getName()
                                                : "?",
                                purchase.getValidatedAt());
                ticketValidationPublisher.publishTicketValidated(event);
        }

        public String getQrCode(Long purchaseId, User requester) {
                return findAccessible(purchaseId, requester).getQrCode();
        }

        private Purchase findBySessionWithLock(String sessionId) {
                return purchaseRepository.findByStripeSessionIdWithLock(sessionId)
                                .orElseThrow(PurchaseService::purchaseNotFound);
        }

        private Purchase findAccessible(Long id, User requester) {
                Purchase purchase = purchaseRepository.findById(id).orElseThrow(PurchaseService::purchaseNotFound);
                requireAccess(purchase, requester);
                return purchase;
        }

        // Answers "not found" rather than "forbidden", so that customers cannot
        // discover which purchases exist.
        private static void requireAccess(Purchase purchase, User requester) {
                boolean isOwner = purchase.getUser() != null
                                && purchase.getUser().getId().equals(requester.getId());
                if (!isOwner && requester.getRole() != Role.ADMIN) {
                        throw purchaseNotFound();
                }
        }

        private static EntityNotFoundException purchaseNotFound() {
                return new EntityNotFoundException("Purchase not found");
        }

        private PurchaseResponse toResponse(Purchase purchase) {
                String eventName = null;
                String ticketTypeName = null;
                if (purchase.getTicket() != null) {
                        if (purchase.getTicket().getEvent() != null) {
                                eventName = purchase.getTicket().getEvent().getName();
                        }
                        if (purchase.getTicket().getTicketType() != null) {
                                ticketTypeName = purchase.getTicket().getTicketType().getName();
                        }
                }
                return new PurchaseResponse(
                                purchase.getId(),
                                purchase.getStatus(),
                                purchase.getPaymentDate(),
                                purchase.getTotalAmount(),
                                purchase.getQuantity(),
                                purchase.getCurrency(),
                                purchase.getVerified(),
                                purchase.getUser() != null ? purchase.getUser().getId() : null,
                                purchase.getUser() != null ? purchase.getUser().getEmail() : null,
                                purchase.getTicket() != null ? purchase.getTicket().getId() : null,
                                eventName,
                                ticketTypeName,
                                purchase.getValidatedAt(),
                                purchase.getCreatedAt(),
                                purchase.getUpdatedAt());
        }
}
