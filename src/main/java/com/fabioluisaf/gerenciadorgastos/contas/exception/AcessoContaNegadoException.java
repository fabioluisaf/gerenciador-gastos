package com.fabioluisaf.gerenciadorgastos.contas.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.gerenciadorgastos.shared.exception.NegocioException;

public class AcessoContaNegadoException extends NegocioException {

	public AcessoContaNegadoException(HttpStatus status, String codigo) {
		super(status, codigo);
	}
}
