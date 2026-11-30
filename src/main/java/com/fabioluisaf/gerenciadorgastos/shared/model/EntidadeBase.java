package com.fabioluisaf.gerenciadorgastos.shared.model;

import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class EntidadeBase {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Override
	public boolean equals(Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (!(objeto instanceof EntidadeBase outra)) {
			return false;
		}
		final var identificador = getId();

		return identificador != null && identificador.equals(outra.getId());
	}

	@Override
	public int hashCode() {
		return EntidadeBase.class.hashCode();
	}
}
