package com.fabioluisaf.gerenciadorgastos.contas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import com.fabioluisaf.gerenciadorgastos.contas.identidade.FixoProvedorIdentidade;
import com.fabioluisaf.gerenciadorgastos.contas.identidade.IdentidadeExterna;
import com.fabioluisaf.gerenciadorgastos.contas.identidade.IdentidadeProperties;
import com.fabioluisaf.gerenciadorgastos.contas.identidade.TailscaleProvedorIdentidade;

class IdentidadeTest {

	private final TailscaleProvedorIdentidade tailscale = new TailscaleProvedorIdentidade();

	@Test
	void leLoginENomeDosCabecalhosDoTailscale() {
		final var request = new MockHttpServletRequest();
		request.addHeader(TailscaleProvedorIdentidade.CABECALHO_LOGIN, " Ana@Exemplo.com ");
		request.addHeader(TailscaleProvedorIdentidade.CABECALHO_NOME, "=?utf-8?q?F=C3=A1bio?= =?utf-8?b?TMO6aXM=?=");

		assertEquals(new IdentidadeExterna("tailscale", "ana@exemplo.com", "FábioLúis"),
				tailscale.identificar(request).orElseThrow());
	}

	@Test
	void cortaNomeMaiorQueAColunaSemQuebrarCaracteres() {
		final var request = new MockHttpServletRequest();
		request.addHeader(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "longo@exemplo.com");
		request.addHeader(TailscaleProvedorIdentidade.CABECALHO_NOME, "😀".repeat(300));

		final var nome = tailscale.identificar(request).orElseThrow().nome();

		assertEquals(IdentidadeExterna.TAMANHO_MAXIMO_NOME, nome.codePointCount(0, nome.length()));
		assertEquals("😀".repeat(IdentidadeExterna.TAMANHO_MAXIMO_NOME), nome);
	}

	@Test
	void usaOLoginComoNomeQuandoONomeNaoVemEMantemTextoMalCodificado() {
		final var semNome = new MockHttpServletRequest();
		semNome.addHeader(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "bia@exemplo.com");
		final var nomeQuebrado = new MockHttpServletRequest();
		nomeQuebrado.addHeader(TailscaleProvedorIdentidade.CABECALHO_LOGIN, "bia@exemplo.com");
		nomeQuebrado.addHeader(TailscaleProvedorIdentidade.CABECALHO_NOME, "=?utf-8?q?Bia=C?=");

		assertEquals("bia@exemplo.com", tailscale.identificar(semNome).orElseThrow().nome());
		assertEquals("=?utf-8?q?Bia=C?=", tailscale.identificar(nomeQuebrado).orElseThrow().nome());
	}

	@Test
	void naoIdentificaSemCabecalhoDeLogin() {
		final var request = new MockHttpServletRequest();
		request.addHeader(TailscaleProvedorIdentidade.CABECALHO_NOME, "Alguém");

		assertTrue(tailscale.identificar(request).isEmpty());
	}

	@Test
	void provedorFixoExigeSujeitoEIdentificaSempreOMesmoUsuario() {
		final var properties = new IdentidadeProperties("fixo", null, null,
				new IdentidadeProperties.Fixo(" Dev@Local ", null));

		assertEquals(new IdentidadeExterna("fixo", "dev@local", "dev@local"),
				new FixoProvedorIdentidade(properties).identificar(new MockHttpServletRequest()).orElseThrow());

		final var semFixo = new IdentidadeProperties("fixo", null, null, null);
		assertThrows(IllegalStateException.class, () -> new FixoProvedorIdentidade(semFixo));
	}

	@Test
	void listaDePermitidosVaziaAceitaTodosEPreenchidaIgnoraMaiusculas() {
		final var todos = new IdentidadeProperties(null, List.of(), null, null);
		final var alguns = new IdentidadeProperties(null, List.of(" Ana@Exemplo.com ", ""), " Ana@Exemplo.com ", null);

		assertEquals("tailscale", todos.provedor());
		assertTrue(todos.permite("qualquer@exemplo.com"));
		assertTrue(alguns.permite("ana@exemplo.com"));
		assertFalse(alguns.permite("intruso@exemplo.com"));
		assertEquals("ana@exemplo.com", alguns.donoDadosLegados());
	}
}
