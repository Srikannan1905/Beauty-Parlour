package com.example.beauty.controller.api;

import com.example.beauty.model.Offer;
import com.example.beauty.service.OfferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offers")
@Tag(name = "Offers", description = "Offer and discount management endpoints")
public class ApiOfferController {

    private final OfferService offerService;

    public ApiOfferController(OfferService offerService) {
        this.offerService = offerService;
    }

    @GetMapping
    @Operation(summary = "Get all offers", description = "Get all available offers")
    public ResponseEntity<List<Offer>> getAllOffers() {
        List<Offer> offers = offerService.getActiveOffers();
        return ResponseEntity.ok(offers);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get offer by ID", description = "Get a specific offer by its ID")
    public ResponseEntity<Offer> getOfferById(@PathVariable Long id) {
        return offerService.getOfferById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create offer", description = "Create a new offer (Admin only)")
    public ResponseEntity<Offer> createOffer(@RequestBody Offer offer) {
        Offer created = offerService.createOffer(offer);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update offer", description = "Update an existing offer (Admin only)")
    public ResponseEntity<Offer> updateOffer(@PathVariable Long id, @RequestBody Offer offer) {
        Offer updated = offerService.updateOffer(id, offer);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/calculate-discount")
    @Operation(summary = "Calculate discount", description = "Calculate discount for a given offer code and amount")
    public ResponseEntity<Map<String, Object>> calculateDiscount(@RequestBody Map<String, Object> request) {
        String code = (String) request.get("code");
        BigDecimal amount = new BigDecimal(request.get("amount").toString());
        
        BigDecimal discount = offerService.calculateDiscount(code, amount);
        
        Map<String, Object> response = new HashMap<>();
        response.put("originalAmount", amount);
        response.put("discount", discount);
        response.put("finalAmount", amount.subtract(discount));
        
        return ResponseEntity.ok(response);
    }
}
