package com.fabioluisaf.gerenciadorgastos.contas.identidade;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
@ConditionalOnProperty(prefix = "api.identidade", name = "provedor", havingValue = "tailscale", matchIfMissing = true)
public class TailscaleProvedorIdentidade implements ProvedorIdentidade {

	public static final String PROVEDOR = "tailscale";
	public static final String CABECALHO_LOGIN = "Tailscale-User-Login";
	public static final String CABECALHO_NOME = "Tailscale-User-Name";

	private static final Pattern PALAVRA_CODIFICADA = Pattern.compile("=\\?([^?]+)\\?([bBqQ])\\?([^?]*)\\?=");
	private static final Pattern ESPACO_ENTRE_PALAVRAS = Pattern.compile("(\\?=)\\s+(=\\?)");

	@Override
	public Optional<IdentidadeExterna> identificar(HttpServletRequest request) {
		final var login = decodificar(request.getHeader(CABECALHO_LOGIN));
		if (login == null || login.isBlank()) {
			return Optional.empty();
		}
		final var sujeito = login.trim().toLowerCase(Locale.ROOT);
		final var nome = decodificar(request.getHeader(CABECALHO_NOME));

		return Optional.of(new IdentidadeExterna(PROVEDOR, sujeito, nome == null || nome.isBlank() ? sujeito : nome.trim()));
	}

	static String decodificar(String valor) {
		if (valor == null) {
			return null;
		}
		final var correspondencia = PALAVRA_CODIFICADA.matcher(ESPACO_ENTRE_PALAVRAS.matcher(valor).replaceAll("$1$2"));

		return correspondencia.replaceAll(palavra -> Matcher.quoteReplacement(
				decodificarPalavra(palavra.group(1), palavra.group(2), palavra.group(3), palavra.group())));
	}

	private static String decodificarPalavra(String nomeCharset, String codificacao, String texto, String original) {
		try {
			final var bytes = "b".equalsIgnoreCase(codificacao) ? Base64.getDecoder().decode(texto) : decodificarQ(texto);

			return new String(bytes, Charset.forName(nomeCharset));
		} catch (IllegalArgumentException | IndexOutOfBoundsException _) {
			return original;
		}
	}

	private static byte[] decodificarQ(String texto) {
		final var saida = new ByteArrayOutputStream();
		var indice = 0;
		while (indice < texto.length()) {
			final var caractere = texto.charAt(indice);
			if (caractere == '=') {
				saida.write(HexFormat.fromHexDigits(texto, indice + 1, indice + 3));
				indice += 3;
			} else {
				saida.writeBytes(String.valueOf(caractere == '_' ? ' ' : caractere).getBytes(StandardCharsets.UTF_8));
				indice++;
			}
		}

		return saida.toByteArray();
	}
}
