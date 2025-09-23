package com.niwasa.propertylisting.utility;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class BooleanToYesNoConverter implements AttributeConverter<Boolean, String> {
    
    @Override
    public String convertToDatabaseColumn(Boolean attribute) {
        if (attribute == null) return "Y";
        return attribute ? "Y":"N";
    }

    @Override
    public Boolean convertToEntityAttribute(String dbAttribute) {
        if (dbAttribute == null) return true;
        return "Y".equalsIgnoreCase(dbAttribute);
    }
}
