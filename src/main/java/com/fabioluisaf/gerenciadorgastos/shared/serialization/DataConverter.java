package com.fabioluisaf.gerenciadorgastos.shared.serialization;

import java.time.LocalDate;
import java.util.Arrays;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import com.fabioluisaf.gerenciadorgastos.shared.constantes.FormatoData;

@Component
public class DataConverter implements Converter<String, LocalDate> {

	private static final LeitorTemporal<LocalDate> LEITOR = new LeitorTemporal<>(
			Arrays.stream(FormatoData.values()).map(formato -> formato.getFormato()), LocalDate::from);

	@Override
	public LocalDate convert(String valor) {
		return LEITOR.ler(valor).orElseThrow(() -> new IllegalArgumentException("DATA_INVALIDA"));
	}
}
