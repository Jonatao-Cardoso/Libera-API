package com.libera.app.conta;

import java.util.List;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.subclasse.Subclasse;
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
@Table(name = "contas")
@SuperBuilder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Conta extends BaseEntity {
    @Column(nullable = false, length = 20)
    private String codigo;

    @Column(nullable = false, length = 20)
    private String codigoPrimavera;

    @Column(nullable = false)
    private String nome;

    
    // Relacionamento para subcontas
    @ManyToOne
    @JoinColumn(name = "conta_pai_id")
    private Conta contaPai; 
    
    @OneToMany(mappedBy = "contaPai", cascade = CascadeType.ALL)
    @OrderBy("codigo ASC")
    private List<Conta> subcontas; 
    
    
    @ManyToOne
    @JoinColumn(name = "subclasse_id")
    private Subclasse subclasse;
    
    private Boolean defaultAccount;

    @ManyToOne
    @JoinColumn(name = "customer_company_id")
    private CustomerCompany customerCompany;

    public void setSubcontas(List<Conta> subcontas) {
        // Define a lista de subcontas e atualiza a contaPai de cada subconta
        this.subcontas = subcontas;
        if (subcontas != null) {
            for (Conta subconta : subcontas) {
                subconta.setContaPai(this);
            }
        }
    }

}
