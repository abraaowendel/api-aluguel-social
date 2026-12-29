package com.api.aluguelsocial.models.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.YearMonth;

public record ReciboUpdateDTO(

        @Positive(message = "O valor deve ser maior que zero.")
        BigDecimal valor,

        @NotNull(message = "Data de referência não pode ser nula")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM") YearMonth referencia

) {}
