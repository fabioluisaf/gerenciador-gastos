package com.fabioluisaf.gerenciadorgastos.contas.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

	public static final String PROVEDOR_LEGADO = "legado";

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Setter
	private UUID id;

	@Column(nullable = false, length = 50)
	private String provedor;

	@Column(nullable = false)
	private String sujeito;

	@Column(nullable = false)
	@Setter
	private String nome;

	@Column(name = "criado_em", nullable = false, updatable = false)
	private Instant criadoEm;

	public Usuario(String provedor, String sujeito, String nome) {
		this.provedor = provedor;
		this.sujeito = sujeito;
		this.nome = nome;
	}

	public boolean isLegado() {
		return PROVEDOR_LEGADO.equals(provedor);
	}

	public void vincular(String provedor, String sujeito) {
		this.provedor = provedor;
		this.sujeito = sujeito;
	}

	@PrePersist
	void definirCriacao() {
		if (criadoEm == null) {
			criadoEm = Instant.now();
		}
	}

	@Override
	public boolean equals(Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (!(objeto instanceof Usuario outro)) {
			return false;
		}
		final var identificador = getId();

		return identificador != null && identificador.equals(outro.getId());
	}

	@Override
	public int hashCode() {
		return Usuario.class.hashCode();
	}
}
