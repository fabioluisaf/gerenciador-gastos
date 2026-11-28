package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import java.util.UUID;

import com.fabioluisaf.gerenciadorgastos.contas.model.Permissao;

public record ContaAtual(UUID usuarioId, UUID contaId, Permissao permissao) {

	public static ContaAtual propria(UUID usuarioId) {
		return new ContaAtual(usuarioId, usuarioId, Permissao.DONO);
	}
}
