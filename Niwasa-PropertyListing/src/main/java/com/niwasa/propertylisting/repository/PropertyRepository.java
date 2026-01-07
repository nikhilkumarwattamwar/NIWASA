package com.niwasa.propertylisting.repository;


import com.niwasa.propertylisting.entity.Property;
import org.apache.catalina.Host;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    @Query("SELECT p FROM Property p WHERE p.isDeleted = false")
    List<Property> findAllActive();

    @Query("SELECT p FROM Property p WHERE p.id = :id AND p.isDeleted = false")
    Optional<Property> findActiveById(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Property p " +
           "LEFT JOIN FETCH p.pricingDetail " +
           "LEFT JOIN FETCH p.amenities " +
           "WHERE p.id = :id AND p.isDeleted = false")
    Optional<Property> findActiveByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Property p " +
           "LEFT JOIN FETCH p.pricingDetail " +
           "LEFT JOIN FETCH p.amenities " +
           "WHERE p.isDeleted = false")
    List<Property> findAllActiveWithDetails();

    @Query("SELECT p FROM Property p " +
           "LEFT JOIN FETCH p.images " +
           "WHERE p.id = :id AND p.isDeleted = false")
    Optional<Property> findActiveByIdWithImages(@Param("id") Long id);

    @Query("SELECT p FROM Property p " +
           "LEFT JOIN FETCH p.availabilityList " +
           "WHERE p.id = :id AND p.isDeleted = false")
    Optional<Property> findActiveByIdWithAvailability(@Param("id") Long id);

    /*
       Comprehensive query to fetch property with all child entities
       This avoids the "multiple bags" issue by using separate queries
     */
    @Query("SELECT DISTINCT p FROM Property p " +
           "LEFT JOIN FETCH p.pricingDetail " +
           "LEFT JOIN FETCH p.amenities a " +
           "WHERE p.id = :id AND p.isDeleted = false")
    Optional<Property> findActiveByIdWithPricingAndAmenities(@Param("id") Long id);

    Optional<Property> findByIdAndHostId(Long propertyId, Long hostId);
}

