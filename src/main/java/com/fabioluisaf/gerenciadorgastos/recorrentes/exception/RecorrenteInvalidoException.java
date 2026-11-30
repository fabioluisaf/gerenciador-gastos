package com.fabioluisaf.gerenciadorgastos.recorrentes.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.gerenciadorgastos.shared.exception.NegocioException;

public class RecorrenteInvalidoException extends NegocioException {

	public RecorrenteInvalidoException(String codigo) {
		super(HttpStatus.BAD_REQUEST, codigo);
	}
}
