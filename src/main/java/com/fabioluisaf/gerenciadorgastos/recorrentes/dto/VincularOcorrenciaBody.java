package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record VincularOcorrenciaBody(@NotNull UUID gastoId) {
}
