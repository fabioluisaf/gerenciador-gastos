package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fabioluisaf.gerenciadorgastos.contas.identidade.IdentidadeProperties;
import com.fabioluisaf.gerenciadorgastos.contas.identidade.ProvedorIdentidade;
import com.fabioluisaf.gerenciadorgastos.contas.service.CompartilhamentoService;
import com.fabioluisaf.gerenciadorgastos.contas.service.UsuarioService;
import com.fabioluisaf.gerenciadorgastos.shared.dto.ErroResponse;
import com.fabioluisaf.gerenciadorgastos.shared.presentation.ApiResponsePresenter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class ContaFilter extends OncePerRequestFilter {

	public static final String CABECALHO_CONTA = "X-Conta-Id";

	private static final Set<String> METODOS_DE_LEITURA = Set.of("GET", "HEAD", "OPTIONS");
	private static final List<String> ROTAS_PESSOAIS = List.of("/me", "/compartilhamentos");

	private final ProvedorIdentidade provedor;
	private final IdentidadeProperties properties;
	private final UsuarioService usuarioService;
	private final CompartilhamentoService compartilhamentoService;
	private final ApiResponsePresenter presenter;
	private final ObjectMapper mapper;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		final var identidade = provedor.identificar(request).orElse(null);
		if (identidade == null) {
			responderErro(request, response, HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO");
			return;
		}
		if (!properties.permite(identidade.sujeito())) {
			responderErro(request, response, HttpStatus.FORBIDDEN, "ACESSO_NEGADO");
			return;
		}
		final var usuarioId = usuarioService.identificar(identidade).getId();

		final ContaAtual conta;
		final var contaSolicitada = request.getHeader(CABECALHO_CONTA);
		if (contaSolicitada == null || contaSolicitada.isBlank() || comecaCom(caminho(request), ROTAS_PESSOAIS)) {
			conta = ContaAtual.propria(usuarioId);
		} else {
			final UUID contaId;
			try {
				contaId = UUID.fromString(contaSolicitada.trim());
			} catch (IllegalArgumentException _) {
				responderErro(request, response, HttpStatus.BAD_REQUEST, "CONTA_INVALIDA");
				return;
			}
			final var permissao = compartilhamentoService.permissao(usuarioId, contaId).orElse(null);
			if (permissao == null) {
				responderErro(request, response, HttpStatus.FORBIDDEN, "CONTA_NAO_COMPARTILHADA");
				return;
			}
			if (!permissao.podeEditar() && !METODOS_DE_LEITURA.contains(request.getMethod())) {
				responderErro(request, response, HttpStatus.FORBIDDEN, "CONTA_SOMENTE_LEITURA");
				return;
			}
			conta = new ContaAtual(usuarioId, contaId, permissao);
		}

		request.setAttribute(ContextoConta.ATRIBUTO, conta);
		chain.doFilter(request, response);
	}

	private static String caminho(HttpServletRequest request) {
		return request.getRequestURI().substring(request.getContextPath().length());
	}

	private static boolean comecaCom(String caminho, List<String> rotas) {
		return rotas.stream().anyMatch(rota -> caminho.equals(rota) || caminho.startsWith(rota + "/"));
	}

	private void responderErro(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
			String mensagem) throws IOException {
		final var erro = new ErroResponse(status.value(), mensagem, request.getRequestURI(), Instant.now(), List.of());
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		mapper.writeValue(response.getOutputStream(), presenter.apresentar(erro));
	}
}
