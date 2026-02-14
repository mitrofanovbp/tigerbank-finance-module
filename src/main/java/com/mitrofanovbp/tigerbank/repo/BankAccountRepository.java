package com.mitrofanovbp.tigerbank.repo;

import com.mitrofanovbp.tigerbank.model.BankAccount;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BankAccountRepository {
    BankAccount save(BankAccount account);
    Optional<BankAccount> findById(UUID id);
    List<BankAccount> findAll();
    void deleteById(UUID id);
    void deleteAll();
}
