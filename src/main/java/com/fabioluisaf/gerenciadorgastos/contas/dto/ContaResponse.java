package com.fabioluisaf.gerenciadorgastos.contas.dto;

import java.util.UUID;

import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;

public record ContaResponse(UUID id, String nome, Permissao permissao) {
}
