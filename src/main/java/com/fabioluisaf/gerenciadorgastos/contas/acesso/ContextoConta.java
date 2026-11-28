package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Component
public class ContextoConta {

	public static final String ATRIBUTO = ContextoConta.class.getName() + ".CONTA_ATUAL";

	public Optional<ContaAtual> atual() {
		final var atributos = RequestContextHolder.getRequestAttributes();
		if (atributos == null) {
			return Optional.empty();
		}

		return Optional.ofNullable((ContaAtual) atributos.getAttribute(ATRIBUTO, RequestAttributes.SCOPE_REQUEST));
	}

	public ContaAtual exigir() {
		return atual().orElseThrow(() -> new IllegalStateException("Requisição sem conta identificada"));
	}
}
