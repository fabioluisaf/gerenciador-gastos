package com.fabioluisaf.gerenciadorgastos.contas.exception;

public class CompartilhamentoInvalidoException extends RuntimeException {

	public CompartilhamentoInvalidoException(String codigo) {
		super(codigo);
	}
}
