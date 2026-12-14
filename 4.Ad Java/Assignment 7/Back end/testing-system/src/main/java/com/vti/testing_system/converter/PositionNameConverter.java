package com.vti.testing_system.converter;

import com.vti.testing_system.enums.PositionName;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PositionNameConverter implements AttributeConverter<PositionName, String> {

    @Override
    public String convertToDatabaseColumn(PositionName positionName) {
        if (positionName == null) {
            return null;
        }
        return positionName.getValue();
    }

    @Override
    public PositionName convertToEntityAttribute(String sqlValue) {
        if (sqlValue == null) {
            return null;
        }
        return PositionName.toEnum(sqlValue);
    }
}
