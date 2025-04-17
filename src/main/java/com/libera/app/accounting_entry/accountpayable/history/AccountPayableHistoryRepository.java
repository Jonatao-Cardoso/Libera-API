package com.libera.app.accounting_entry.accountpayable.history;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountPayableHistoryRepository
        extends JpaRepository<AccountPayableHistory, Long> {

}
