package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;

import tools.jackson.databind.annotation.JsonSerialize;

public record AumentoResponse(
    BigDecimal valorAnterior,

    BigDecimal valorAtual,

    @JsonSerialize(using = DataSerializer.class)
    LocalDate data
) {
}
