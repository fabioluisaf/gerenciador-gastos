package com.fabioluisaf.gerenciadorgastos.contas.dto;

import java.util.UUID;

import com.fabioluisaf.gerenciadorgastos.contas.model.Compartilhamento;
import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;

public record CompartilhamentoResponse(UUID usuarioId, String nome, Permissao permissao) {

	public static CompartilhamentoResponse from(Compartilhamento compartilhamento) {
		final var convidado = compartilhamento.getConvidado();

		return new CompartilhamentoResponse(convidado.getId(), convidado.getNome(), compartilhamento.getPermissao());
	}
}
