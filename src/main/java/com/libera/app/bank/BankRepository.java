package com.libera.app.bank;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BankRepository extends JpaRepository<Bank, Long> {

    List<Bank> findAllByCustomerCompanyId(Long id);

    List<Bank> findByBankAcronym(String string);

    List<Bank> findAllByCustomerCompanyIdAndType(Long id, BankType type);

    void deleteAllByCustomerCompanyId(Long id);

}
