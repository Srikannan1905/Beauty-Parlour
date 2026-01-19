package com.example.beauty.service;

import com.example.beauty.model.Offer;
import com.example.beauty.model.DiscountType;
import com.example.beauty.repository.OfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final AuditLogService auditLogService;

    public OfferService(OfferRepository offerRepository, AuditLogService auditLogService) {
        this.offerRepository = offerRepository;
        this.auditLogService = auditLogService;
    }

    public List<Offer> getAllOffers() {
        return offerRepository.findAll();
    }

    public List<Offer> getActiveOffers() {
        return offerRepository.findActiveOffers(OffsetDateTime.now());
    }

    public Optional<Offer> getOfferById(Long id) {
        return offerRepository.findById(id);
    }

    @Transactional
    public Offer createOffer(Offer offer) {
        offer.setCreatedAt(OffsetDateTime.now());
        return offerRepository.save(offer);
    }

    @Transactional
    public Offer updateOffer(Long id, Offer offerDetails) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offer not found"));

        offer.setName(offerDetails.getName());
        offer.setDescription(offerDetails.getDescription());
        offer.setDiscountType(offerDetails.getDiscountType());
        offer.setDiscountValue(offerDetails.getDiscountValue());
        offer.setMinOrderValue(offerDetails.getMinOrderValue());
        offer.setMaxDiscountAmount(offerDetails.getMaxDiscountAmount());
        offer.setValidFrom(offerDetails.getValidFrom());
        offer.setValidTo(offerDetails.getValidTo());
        offer.setActive(offerDetails.isActive());
        offer.setUsageLimit(offerDetails.getUsageLimit());

        return offerRepository.save(offer);
    }

    public BigDecimal calculateDiscount(String code, BigDecimal amount) {
        Optional<Offer> offerOpt = offerRepository.findValidOffer(code, OffsetDateTime.now());
        
        if (offerOpt.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Offer offer = offerOpt.get();

        // Check minimum order value
        if (offer.getMinOrderValue() != null && amount.compareTo(offer.getMinOrderValue()) < 0) {
            return BigDecimal.ZERO;
        }

        // Check usage limit
        if (offer.getUsageLimit() != null && offer.getUsedCount() >= offer.getUsageLimit()) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount;
        if (offer.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = amount.multiply(offer.getDiscountValue()).divide(BigDecimal.valueOf(100));
        } else {
            discount = offer.getDiscountValue();
        }

        // Apply max discount limit
        if (offer.getMaxDiscountAmount() != null && discount.compareTo(offer.getMaxDiscountAmount()) > 0) {
            discount = offer.getMaxDiscountAmount();
        }

        return discount;
    }

    @Transactional
    public void incrementUsageCount(String code) {
        Optional<Offer> offerOpt = offerRepository.findByCode(code);
        if (offerOpt.isPresent()) {
            Offer offer = offerOpt.get();
            offer.setUsedCount(offer.getUsedCount() + 1);
            offerRepository.save(offer);
        }
    }
}
