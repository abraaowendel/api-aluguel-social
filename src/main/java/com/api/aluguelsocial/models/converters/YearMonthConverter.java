package com.api.aluguelsocial.models.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDate;
import java.time.YearMonth;

@Converter
public class YearMonthConverter implements AttributeConverter<YearMonth, LocalDate> {

    @Override
    public LocalDate convertToDatabaseColumn(YearMonth value) {
        return value == null ? null : value.atDay(1);
    }

    @Override
    public YearMonth convertToEntityAttribute(LocalDate value) {
        return value == null ? null : YearMonth.from(value);
    }
}
