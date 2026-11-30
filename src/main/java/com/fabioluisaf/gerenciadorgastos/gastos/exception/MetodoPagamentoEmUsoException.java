package com.fabioluisaf.gerenciadorgastos.gastos.exception;

import org.springframework.http.HttpStatus;

import com.fabioluisaf.gerenciadorgastos.shared.exception.NegocioException;

public class MetodoPagamentoEmUsoException extends NegocioException {

	public MetodoPagamentoEmUsoException() {
		super(HttpStatus.CONFLICT, "METODO_PAGAMENTO_EM_USO");
	}
}
