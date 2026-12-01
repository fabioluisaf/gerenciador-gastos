package com.fabioluisaf.gerenciadorgastos.recorrentes.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.response.listagem.MetodoPagamentoResumidoResponse;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.DiaSemana;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.Frequencia;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import com.fabioluisaf.gerenciadorgastos.shared.serialization.DataSerializer;

import tools.jackson.databind.annotation.JsonSerialize;

public record RecorrenteResponse(
    UUID id,

    String nome,

    BigDecimal valor,

    boolean valorEstimado,

    String categoria,

    UUID metodoPagamentoId,

    MetodoPagamentoResumidoResponse metodoPagamento,

    String descricao,

    Frequencia frequencia,

    int intervalo,

    List<DiaSemana> diasSemana,

    @JsonSerialize(using = DataSerializer.class)
    LocalDate inicio,

    @JsonSerialize(using = DataSerializer.class)
    LocalDate fim,

    boolean lancamentoAutomatico,

    @JsonSerialize(using = DataSerializer.class)
    LocalDate proximaData,

    int pendentes,

    AumentoResponse aumento,

    String grupoPlanejamento
) {

	public static RecorrenteResponse from(
			GastoRecorrente entidade, List<OcorrenciaRecorrente> maisRecentesPrimeiro, LocalDate hoje) {

		final var resolvidas = maisRecentesPrimeiro.stream()
				.filter(OcorrenciaRecorrente::isResolvida)
				.map(OcorrenciaRecorrente::getData)
				.collect(Collectors.toSet());
		final var pendentes = entidade.datasEntre(entidade.getAcompanharDesde(), hoje).stream()
				.filter(data -> !resolvidas.contains(data))
				.count();

		return new RecorrenteResponse(
				entidade.getId(),
				entidade.getNome(),
				entidade.getValor(),
				entidade.isValorEstimado(),
				entidade.getCategoria(),
				entidade.getMetodoPagamento().getId(),
				MetodoPagamentoResumidoResponse.from(entidade.getMetodoPagamento()),
				entidade.getDescricao(),
				entidade.getFrequencia(),
				entidade.getIntervalo(),
				entidade.getAgenda().diasSemana(),
				entidade.getInicio(),
				entidade.getFim(),
				entidade.isLancamentoAutomatico(),
				entidade.proximaData(hoje, resolvidas).orElse(null),
				(int) pendentes,
				aumento(maisRecentesPrimeiro),
				entidade.getGrupoPlanejamento()
		);
	}

	private static AumentoResponse aumento(List<OcorrenciaRecorrente> maisRecentesPrimeiro) {
		final var lancadas = maisRecentesPrimeiro.stream()
				.filter(ocorrencia -> ocorrencia.getGasto() != null)
				.limit(2)
				.toList();
		if (lancadas.size() < 2) {
			return null;
		}
		final var atual = lancadas.get(0);
		final var anterior = lancadas.get(1).getGasto().getValor();

		return atual.getGasto().getValor().compareTo(anterior) > 0
				? new AumentoResponse(anterior, atual.getGasto().getValor(), atual.getData())
				: null;
	}
}
