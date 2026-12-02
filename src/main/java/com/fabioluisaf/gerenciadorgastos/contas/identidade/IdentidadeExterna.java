package com.fabioluisaf.gerenciadorgastos.contas.identidade;

public record IdentidadeExterna(String provedor, String sujeito, String nome) {

	public static final int TAMANHO_MAXIMO_NOME = 255;

	public IdentidadeExterna {
		if (nome != null && nome.codePointCount(0, nome.length()) > TAMANHO_MAXIMO_NOME) {
			nome = nome.substring(0, nome.offsetByCodePoints(0, TAMANHO_MAXIMO_NOME));
		}
	}
}
