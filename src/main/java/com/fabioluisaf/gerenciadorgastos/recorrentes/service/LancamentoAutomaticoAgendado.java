package com.fabioluisaf.gerenciadorgastos.recorrentes.service;

import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fabioluisaf.gerenciadorgastos.contas.acesso.ContextoConta;
import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import com.fabioluisaf.gerenciadorgastos.contas.repository.UsuarioRepository;
import com.fabioluisaf.gerenciadorgastos.recorrentes.repository.GastoRecorrenteRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class LancamentoAutomaticoAgendado {

	private final UsuarioRepository usuarioRepository;
	private final GastoRecorrenteRepository recorrenteRepository;
	private final OcorrenciaRecorrenteService ocorrenciaService;
	private final ContextoConta contexto;

	@Scheduled(initialDelayString = "PT20S", fixedDelayString = "PT15M")
	public void lancar() {
		usuarioRepository.findAll().stream()
				.map(Usuario::getId)
				.forEach(contaId -> contexto.executarComo(contaId, () -> lancarDaContaAtual(contaId)));
	}

	private void lancarDaContaAtual(UUID contaId) {
		try {
			recorrenteRepository.listarIdsAutomaticos().forEach(this::lancarRecorrente);
		} catch (RuntimeException excecao) {
			log.error("Falha ao listar os gastos recorrentes da conta {}", contaId, excecao);
		}
	}

	private void lancarRecorrente(UUID recorrenteId) {
		try {
			ocorrenciaService.lancarAutomaticas(recorrenteId);
		} catch (RuntimeException excecao) {
			log.error("Falha ao lançar o gasto recorrente {}", recorrenteId, excecao);
		}
	}
}
