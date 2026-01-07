package com.niwasa.propertylisting.repository;


import com.niwasa.propertylisting.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    void deleteByPropertyId(Long propertyId);
    List<Availability> findByPropertyId(Long propertyId);
}

