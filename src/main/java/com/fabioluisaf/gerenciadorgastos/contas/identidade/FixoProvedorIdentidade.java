package com.fabioluisaf.gerenciadorgastos.contas.identidade;

import java.util.Locale;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
@ConditionalOnProperty(prefix = "api.identidade", name = "provedor", havingValue = "fixo")
public class FixoProvedorIdentidade implements ProvedorIdentidade {

	public static final String PROVEDOR = "fixo";

	private final Optional<IdentidadeExterna> identidade;

	public FixoProvedorIdentidade(IdentidadeProperties properties) {
		final var sujeito = properties.fixo().sujeito();
		if (sujeito == null || sujeito.isBlank()) {
			throw new IllegalStateException("Defina api.identidade.fixo.sujeito para usar o provedor de identidade fixo");
		}
		final var normalizado = sujeito.trim().toLowerCase(Locale.ROOT);
		final var nome = properties.fixo().nome();
		identidade = Optional.of(new IdentidadeExterna(
				PROVEDOR, normalizado, nome == null || nome.isBlank() ? normalizado : nome.trim()));
	}

	@Override
	public Optional<IdentidadeExterna> identificar(HttpServletRequest request) {
		return identidade;
	}
}
