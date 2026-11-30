package com.fabioluisaf.gerenciadorgastos.recorrentes.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.PrevisaoMensalResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.RecorrenteInvalidoException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.service.PrevisaoService;
import com.fabioluisaf.gerenciadorgastos.shared.dto.ApiResponse;
import com.fabioluisaf.gerenciadorgastos.shared.presentation.ApiResponsePresenter;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/previsao")
@RequiredArgsConstructor
public class PrevisaoController {

	private static final int MESES_MAXIMOS = 24;

	private final PrevisaoService service;
	private final ApiResponsePresenter presenter;

	@GetMapping
	public ApiResponse<List<PrevisaoMensalResponse>> prever(@RequestParam(defaultValue = "12") int meses) {
		if (meses < 1 || meses > MESES_MAXIMOS) {
			throw new RecorrenteInvalidoException("INTERVALO_INVALIDO");
		}

		return presenter.apresentar(service.prever(meses));
	}
}
