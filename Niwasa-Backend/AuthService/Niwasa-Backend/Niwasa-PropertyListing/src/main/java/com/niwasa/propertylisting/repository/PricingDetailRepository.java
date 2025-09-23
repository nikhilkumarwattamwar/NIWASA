package com.niwasa.propertylisting.repository;

import com.niwasa.propertylisting.entity.PricingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PricingDetailRepository extends JpaRepository<PricingDetail, Long> {

    Optional<PricingDetail> findByPropertyId(Long propertyId);
}

