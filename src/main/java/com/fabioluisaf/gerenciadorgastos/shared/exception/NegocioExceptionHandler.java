package com.fabioluisaf.gerenciadorgastos.shared.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.fabioluisaf.gerenciadorgastos.shared.dto.ApiResponse;
import com.fabioluisaf.gerenciadorgastos.shared.dto.ErroResponse;
import com.fabioluisaf.gerenciadorgastos.shared.presentation.ApiResponsePresenter;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class NegocioExceptionHandler {

	private final ApiResponsePresenter presenter;

	@ExceptionHandler(NegocioException.class)
	public ResponseEntity<ApiResponse<ErroResponse>> tratarNegocio(
			NegocioException excecao, HttpServletRequest request
	) {
		return responder(excecao.getStatus(), excecao.getMessage(), request);
	}

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ApiResponse<ErroResponse>> tratarNaoEncontrado(HttpServletRequest request) {
		return responder(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO", request);
	}

	private ResponseEntity<ApiResponse<ErroResponse>> responder(
			HttpStatus status, String codigo, HttpServletRequest request
	) {
		return ResponseEntity.status(status)
				.body(presenter.apresentarErro(status, codigo, request.getRequestURI()));
	}
}
