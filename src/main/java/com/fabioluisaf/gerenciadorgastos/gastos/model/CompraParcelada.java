package com.fabioluisaf.gerenciadorgastos.gastos.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Formula;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "compras_parceladas")
@Getter
@Setter
@NoArgsConstructor
public class CompraParcelada extends EntidadeDaConta {

	@Column(name = "valor_total", nullable = false, precision = 19, scale = 2)
	private BigDecimal valorTotal;

	@Formula("(select count(*) from gastos g where g.compra_parcelada_id = id)")
	@Setter(AccessLevel.NONE)
	private Long quantidadeParcelas;

	@OneToMany(mappedBy = "compraParcelada", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Gasto> parcelas = new ArrayList<>();
}
