package com.libera.app.subclasse;

import java.util.List;

import com.libera.app.classe.Classe;
import com.libera.app.conta.Conta;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "subclasses")
@SuperBuilder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Subclasse extends BaseEntity {
    @Column(nullable = false)
    private String codigo;

    @Column(nullable = false)
    private String descricao;

    @ManyToOne
    @JoinColumn(name = "classe_id", nullable = false)
    private Classe classe;

    @OneToMany(mappedBy = "subclasse", cascade = CascadeType.ALL)
    @OrderBy("codigo ASC")
    private List<Conta> contas;

}
