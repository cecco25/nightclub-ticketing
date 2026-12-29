package com.ceccopause.nightclub.web;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ceccopause.nightclub.domain.Role;
import com.ceccopause.nightclub.domain.UserPrincipal;
import com.ceccopause.nightclub.service.PurchaseService;
import com.ceccopause.nightclub.web.dto.request.CheckoutRequest;
import com.ceccopause.nightclub.web.dto.request.PurchaseRequest;
import com.ceccopause.nightclub.web.dto.request.ValidateTicketRequest;
import com.ceccopause.nightclub.web.dto.response.CheckoutResponse;
import com.ceccopause.nightclub.web.dto.response.PurchaseResponse;
import com.ceccopause.nightclub.web.dto.response.ValidateTicketResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/purchases", produces = "application/json")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    public List<PurchaseResponse> allPurchases(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal.getUser().getRole() == Role.ADMIN) {
            return purchaseService.findAll();
        }
        return purchaseService.findByUserId(principal.getUser().getId());
    }

    @GetMapping("/{id}")
    public PurchaseResponse purchaseById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        return purchaseService.findById(id, principal.getUser());
    }

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseResponse createPurchase(@Valid @RequestBody PurchaseRequest request) {
        return purchaseService.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePurchase(@PathVariable Long id) {
        purchaseService.delete(id);
    }

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponse> checkout(
            @Valid @RequestBody CheckoutRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {

        Long userId = principal.getUser().getId();
        CheckoutResponse response = purchaseService.createCheckoutSession(req, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/checkout/confirm/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmCheckout(@PathVariable String sessionId, @AuthenticationPrincipal UserPrincipal principal) {
        purchaseService.confirmCheckoutBySession(sessionId, principal.getUser());
    }

    @PostMapping("/checkout/cancel/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelCheckout(@PathVariable String sessionId, @AuthenticationPrincipal UserPrincipal principal) {
        purchaseService.cancelCheckout(sessionId, principal.getUser());
    }

    @GetMapping("/{id}/qr")
    public ResponseEntity<Map<String, String>> getQrCode(@PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        String qrCode = purchaseService.getQrCode(id, principal.getUser());
        if (qrCode == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(Map.of("qrCode", qrCode));
    }

    @PostMapping(path = "/validate", consumes = "application/json")
    public ValidateTicketResponse validateByCode(@Valid @RequestBody ValidateTicketRequest request) {
        return purchaseService.validateByCode(request.code());
    }

    @PostMapping("/{id}/validate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void validatePurchase(@PathVariable Long id) {
        purchaseService.validatePurchase(id);
    }
}
