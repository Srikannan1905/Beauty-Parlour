package com.example.beauty.repository;

import com.example.beauty.model.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    
    Optional<Offer> findByCode(String code);
    
    List<Offer> findByActive(boolean active);
    
    @Query("SELECT o FROM Offer o WHERE o.active = true AND o.validFrom <= :now AND o.validTo >= :now")
    List<Offer> findActiveOffers(@Param("now") OffsetDateTime now);
    
    @Query("SELECT o FROM Offer o WHERE o.code = :code AND o.active = true AND o.validFrom <= :now AND o.validTo >= :now")
    Optional<Offer> findValidOffer(@Param("code") String code, @Param("now") OffsetDateTime now);
}
