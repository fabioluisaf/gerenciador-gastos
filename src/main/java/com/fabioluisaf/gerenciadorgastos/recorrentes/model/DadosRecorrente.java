package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;

public record DadosRecorrente(
	String nome,
	BigDecimal valor,
	boolean valorEstimado,
	String categoria,
	String descricao,
	String grupoPlanejamento,
	LocalDate fim,
	MetodoPagamento metodoPagamento
) {
}
