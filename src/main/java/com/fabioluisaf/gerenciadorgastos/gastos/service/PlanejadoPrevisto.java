package com.fabioluisaf.gerenciadorgastos.gastos.service;

import java.math.BigDecimal;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;

public record PlanejadoPrevisto(MetodoPagamento metodoPagamento, String categoria, String nome, BigDecimal valor) {
}
