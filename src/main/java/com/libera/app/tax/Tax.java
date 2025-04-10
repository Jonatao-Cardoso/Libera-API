package com.libera.app.tax;

import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "taxes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Tax extends BaseEntity {

	private String codigo;
	@Column(columnDefinition = "TEXT")
	private String descricao;
	private String norma;
	private String mencao;
	private boolean free;
	private Double rate;
}
