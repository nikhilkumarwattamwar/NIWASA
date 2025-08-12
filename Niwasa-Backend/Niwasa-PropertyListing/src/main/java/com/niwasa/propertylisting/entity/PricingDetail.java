package com.niwasa.propertylisting.entity;

import jakarta.persistence.*;
import lombok.*;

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

