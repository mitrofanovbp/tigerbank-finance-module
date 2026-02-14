package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.repo.BankAccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public final class AccountService {
    private final BankAccountRepository accounts;

    public AccountService(BankAccountRepository accounts) {
        this.accounts = accounts;
    }

    public BankAccount create(String name, BigDecimal initialBalance) {
        BankAccount a = BankAccount.create(name, initialBalance);
        return accounts.save(a);
    }

    public BankAccount rename(UUID id, String newName) {
        BankAccount a = accounts.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
        a.setName(newName);
        return accounts.save(a);
    }

    public void updateBalance(UUID id, BigDecimal newBalance) {
        BankAccount a = accounts.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
        a.setBalance(newBalance);
        accounts.save(a);
    }

    public List<BankAccount> list() {
        return accounts.findAll();
    }

    public BankAccount get(UUID id) {
        return accounts.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
    }

    public void delete(UUID id) {
        accounts.deleteById(id);
    }
}
