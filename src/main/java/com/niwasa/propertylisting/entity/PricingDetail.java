package com.niwasa.propertylisting.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;



@Entity
@Table(name = "pricing_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double basePrice;

    private String currency;

    private Double discount;

    private String occasion;

    @OneToOne
    @JoinColumn(name = "property_id")
    private Property property;
}

