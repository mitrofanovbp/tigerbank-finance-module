package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.repo.BankAccountRepository;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public final class BalanceRecalculationService {
    private final BankAccountRepository accounts;
    private final OperationRepository operations;

    public BalanceRecalculationService(BankAccountRepository accounts, OperationRepository operations) {
        this.accounts = accounts;
        this.operations = operations;
    }

    public void recalculateAll() {
        Map<UUID, BigDecimal> totals = new HashMap<>();
        for (Operation op : operations.findAll()) {
            BigDecimal delta = (op.getType() == TransactionType.INCOME) ? op.getAmount() : op.getAmount().negate();
            totals.put(op.getBankAccountId(), totals.getOrDefault(op.getBankAccountId(), BigDecimal.ZERO).add(delta));
        }

        for (BankAccount acc : accounts.findAll()) {
            acc.setBalance(totals.getOrDefault(acc.getId(), BigDecimal.ZERO));
            accounts.save(acc);
        }
    }
}
