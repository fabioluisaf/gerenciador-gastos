package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarGastoBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.service.GastoService;
import com.fabioluisaf.gerenciadorgastos.recorrentes.dto.LancarOcorrenciaBody;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.OcorrenciaResolvidaException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.exception.RecorrenteInvalidoException;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.OcorrenciaRecorrenteRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OcorrenciaRecorrenteService {

	private final GastoRecorrenteRepository recorrenteRepository;
	private final OcorrenciaRecorrenteRepository ocorrenciaRepository;
	private final GastoService gastoService;
	private final Clock relogio;

	public Gasto lancar(UUID recorrenteId, LocalDate data, LancarOcorrenciaBody request) {
		final var ocorrencia = bloquearPendente(recorrenteId, data);
		final var gasto = criarGasto(ocorrencia.getRecorrente(), request.valor(), request.data());
		ocorrencia.lancar(gasto);
		ocorrenciaRepository.save(ocorrencia);

		return gasto;
	}

	public void pular(UUID recorrenteId, LocalDate data) {
		final var ocorrencia = bloquearPendente(recorrenteId, data);
		ocorrencia.pular();
		ocorrenciaRepository.save(ocorrencia);
	}

	public void desfazerPulo(UUID recorrenteId, LocalDate data) {
		final var recorrente = bloquear(recorrenteId);
		final var ocorrencia = ocorrenciaRepository.findByRecorrenteIdAndData(recorrenteId, data)
				.orElseThrow(() -> new EntityNotFoundException("Data não resolvida: " + data));
		if (!ocorrencia.isPulada()) {
			throw new OcorrenciaResolvidaException("OCORRENCIA_JA_LANCADA");
		}
		if (!recorrente.aconteceEm(data)) {
			throw new RecorrenteInvalidoException("DATA_FORA_DA_RECORRENCIA");
		}

		ocorrenciaRepository.delete(ocorrencia);
	}

	public void vincular(UUID recorrenteId, LocalDate data, UUID gastoId) {
		final var recorrente = bloquear(recorrenteId);
		final var gasto = gastoService.buscarPorId(gastoId);

		if (!gasto.isRealizado() || gasto.getCompraParcelada() != null) {
			throw new RecorrenteInvalidoException("GASTO_NAO_PODE_SER_VINCULADO");
		}
		if (ocorrenciaRepository.existsByGastoId(gastoId)) {
			throw new OcorrenciaResolvidaException("GASTO_JA_VINCULADO");
		}

		final var ocorrencia = buscarNaoResolvida(recorrente, data);
		ocorrencia.lancar(gasto);
		ocorrenciaRepository.save(ocorrencia);
	}

	public void lancarAutomaticas(UUID recorrenteId) {
		lancarAutomaticas(bloquear(recorrenteId), LocalDate.now(relogio));
	}

	void lancarAutomaticas(GastoRecorrente recorrente, LocalDate hoje) {
		if (!recorrente.isLancamentoAutomatico()) {
			return;
		}
		final var registradas = ocorrenciaRepository.listarPorRecorrente(recorrente.getId()).stream()
				.map(OcorrenciaRecorrente::getData)
				.collect(Collectors.toSet());

		for (final var data : recorrente.datasEntre(recorrente.getAutomaticoDesde(), hoje)) {
			if (!registradas.contains(data)) {
				final var gasto = criarGasto(recorrente, recorrente.getValor(), data);
				gasto.setLancadoAutomaticamente(true);
				final var ocorrencia = new OcorrenciaRecorrente(recorrente, data);
				ocorrencia.lancar(gasto);
				ocorrenciaRepository.save(ocorrencia);
			}
		}
	}

	private Gasto criarGasto(GastoRecorrente recorrente, BigDecimal valor, LocalDate data) {
		return gastoService.criar(new CriarGastoBody(
				data, recorrente.getNome(), valor, recorrente.getCategoria(),
				recorrente.getMetodoPagamento().getId(), null, recorrente.getDescricao(), true,
				recorrente.getGrupoPlanejamento()));
	}

	private OcorrenciaRecorrente bloquearPendente(UUID recorrenteId, LocalDate data) {
		final var recorrente = bloquear(recorrenteId);
		if (!recorrente.aconteceEm(data)) {
			throw new RecorrenteInvalidoException("DATA_FORA_DA_RECORRENCIA");
		}

		return buscarNaoResolvida(recorrente, data);
	}

	private OcorrenciaRecorrente buscarNaoResolvida(GastoRecorrente recorrente, LocalDate data) {
		final var ocorrencia = ocorrenciaRepository.findByRecorrenteIdAndData(recorrente.getId(), data)
				.orElseGet(() -> new OcorrenciaRecorrente(recorrente, data));
		if (ocorrencia.isResolvida()) {
			throw new OcorrenciaResolvidaException("OCORRENCIA_JA_RESOLVIDA");
		}

		return ocorrencia;
	}

	private GastoRecorrente bloquear(UUID id) {
		return recorrenteRepository.buscarBloqueando(id)
				.orElseThrow(() -> new EntityNotFoundException("Gasto recorrente não encontrado: " + id));
	}
}
