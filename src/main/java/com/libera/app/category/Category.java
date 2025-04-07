package com.libera.app.category;

import java.util.List;

import com.libera.app.article.Article;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {
    private String name;
    private String ref;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    private CustomerCompany customerCompany;

    @OneToMany(mappedBy = "category", fetch = FetchType.EAGER)
    private List<Article> articles;
}
