package com.niwasa.propertylisting.entity;

import com.niwasa.propertylisting.utility.ByteArrayConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Property_Images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "image_data")
    @Convert(converter = ByteArrayConverter.class)
    private byte[] imageData;

    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;
}