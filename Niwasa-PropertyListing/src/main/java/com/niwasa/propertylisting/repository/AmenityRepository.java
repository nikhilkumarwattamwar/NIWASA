package com.niwasa.propertylisting.repository;

import com.niwasa.propertylisting.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Long> {

    Optional<Amenity> findByName(String name);
    
    List<Amenity> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT a FROM Amenity a WHERE a.id IN :ids")
    List<Amenity> findAllById(@Param("ids") Set<Long> ids);
    
    boolean existsByName(String name);
    
    @Query("SELECT a FROM Amenity a JOIN a.properties p WHERE p.id = :propertyId")
    List<Amenity> findByPropertyId(@Param("propertyId") Long propertyId);
}
