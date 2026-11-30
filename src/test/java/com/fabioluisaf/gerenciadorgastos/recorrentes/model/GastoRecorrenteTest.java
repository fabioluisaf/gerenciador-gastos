package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

class GastoRecorrenteTest {

	private static LocalDate dia(String data) {
		return LocalDate.parse(data);
	}

	private static List<LocalDate> dias(String... datas) {
		return List.of(datas).stream().map(LocalDate::parse).toList();
	}

	private static GastoRecorrente recorrente(Frequencia frequencia, int intervalo, String inicio) {
		final var recorrente = new GastoRecorrente();
		recorrente.definirAgenda(frequencia, intervalo, dia(inicio), dia(inicio));

		return recorrente;
	}

	@Test
	void mensalNoDia31UsaOUltimoDiaDosMesesCurtosSemPerderODia31() {
		final var recorrente = recorrente(Frequencia.MENSAL, 1, "2027-01-31");

		assertEquals(dias("2027-01-31", "2027-02-28", "2027-03-31", "2027-04-30"),
				recorrente.datasEntre(dia("2027-01-01"), dia("2027-04-30")));
	}

	@Test
	void respeitaOIntervaloSemanalEMensal() {
		assertEquals(dias("2026-12-15", "2026-12-29"),
				recorrente(Frequencia.SEMANAL, 2, "2026-12-01").datasEntre(dia("2026-12-02"), dia("2027-01-01")));
		assertEquals(dias("2027-03-10", "2027-06-10"),
				recorrente(Frequencia.MENSAL, 3, "2026-12-10").datasEntre(dia("2027-01-01"), dia("2027-08-31")));
	}

	@Test
	void anualEm29DeFevereiroCaiNoDia28ForaDoAnoBissexto() {
		assertEquals(dias("2028-02-29", "2029-02-28", "2032-02-29"),
				recorrente(Frequencia.ANUAL, 1, "2028-02-29").datasEntre(dia("2028-01-01"), dia("2032-12-31")).stream()
						.filter(data -> data.getYear() != 2030 && data.getYear() != 2031)
						.toList());
	}

	@Test
	void naoVaiAlemDoFimNemVoltaAntesDeComecarAAcompanhar() {
		final var recorrente = new GastoRecorrente();
		recorrente.definirAgenda(Frequencia.MENSAL, 1, dia("2026-01-05"), dia("2026-11-30"));
		recorrente.setFim(dia("2027-01-05"));

		assertEquals(dias("2026-12-05", "2027-01-05"), recorrente.datasEntre(dia("2026-01-01"), dia("2027-12-31")));
		assertTrue(recorrente.aconteceEm(dia("2026-12-05")));
		assertFalse(recorrente.aconteceEm(dia("2026-11-05")));
		assertFalse(recorrente.aconteceEm(dia("2026-12-06")));
	}

	@Test
	void proximaDataIgnoraAsResolvidasEAcabaNoFim() {
		final var recorrente = recorrente(Frequencia.MENSAL, 1, "2026-12-05");
		recorrente.setFim(dia("2027-01-31"));

		assertEquals(Optional.of(dia("2027-01-05")),
				recorrente.proximaData(dia("2026-12-05"), Set.of(dia("2026-12-05"))));
		assertEquals(Optional.empty(), recorrente.proximaData(dia("2027-01-06"), Set.of()));
	}

	@Test
	void valorEstimadoNuncaELancadoAutomaticamente() {
		final var recorrente = recorrente(Frequencia.MENSAL, 1, "2026-12-05");
		recorrente.definirLancamentoAutomatico(true, dia("2026-12-01"));
		assertTrue(recorrente.isLancamentoAutomatico());

		recorrente.definirLancamentoAutomatico(true, dia("2026-12-20"));
		assertEquals(dia("2026-12-01"), recorrente.getAutomaticoDesde());

		recorrente.setValorEstimado(true);
		recorrente.definirLancamentoAutomatico(true, dia("2026-12-21"));
		assertFalse(recorrente.isLancamentoAutomatico());
	}
}
