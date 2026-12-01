package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import java.util.List;

import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;

public record PrevisaoDetalhada(List<Gasto> gastos, List<OcorrenciaPendente> recorrentes) {
}
