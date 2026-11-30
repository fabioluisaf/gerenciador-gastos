package com.fabioluisaf.gerenciadorgastos.recorrentes.model;

import java.time.LocalDate;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ocorrencias_recorrentes",
		uniqueConstraints = @UniqueConstraint(columnNames = { "gasto_recorrente_id", "data" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OcorrenciaRecorrente extends EntidadeDaConta {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "gasto_recorrente_id", nullable = false)
	@OnDelete(action = OnDeleteAction.CASCADE)
	private GastoRecorrente recorrente;

	@Column(nullable = false)
	private LocalDate data;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "gasto_id", unique = true)
	@OnDelete(action = OnDeleteAction.SET_NULL)
	private Gasto gasto;

	private OcorrenciaRecorrente(GastoRecorrente recorrente, LocalDate data, Gasto gasto) {
		this.recorrente = recorrente;
		this.data = data;
		this.gasto = gasto;
	}

	public static OcorrenciaRecorrente lancada(GastoRecorrente recorrente, LocalDate data, Gasto gasto) {
		return new OcorrenciaRecorrente(recorrente, data, gasto);
	}

	public static OcorrenciaRecorrente pulada(GastoRecorrente recorrente, LocalDate data) {
		return new OcorrenciaRecorrente(recorrente, data, null);
	}

	public boolean isPulada() {
		return gasto == null;
	}
}
