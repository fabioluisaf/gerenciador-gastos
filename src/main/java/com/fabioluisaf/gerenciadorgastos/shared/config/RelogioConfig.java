package com.fabioluisaf.gerenciadorgastos.shared.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RelogioConfig {

	@Bean
	Clock relogio(@Value("${api.fuso-horario}") ZoneId fusoHorario) {
		return Clock.system(fusoHorario);
	}
}
