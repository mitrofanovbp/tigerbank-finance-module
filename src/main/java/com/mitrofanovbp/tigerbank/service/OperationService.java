package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.repo.BankAccountRepository;
import com.mitrofanovbp.tigerbank.repo.CategoryRepository;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public final class OperationService {
    private final OperationRepository operations;
    private final BankAccountRepository accounts;
    private final CategoryRepository categories;

    public OperationService(OperationRepository operations, BankAccountRepository accounts, CategoryRepository categories) {
        this.operations = operations;
        this.accounts = accounts;
        this.categories = categories;
    }

    public Operation addOperation(
            TransactionType type,
            UUID accountId,
            BigDecimal amount,
            LocalDate date,
            String description,
            UUID categoryId
    ) {
        BankAccount acc = accounts.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));

        Category cat = categories.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));

        if (cat.getType() != type) {
            throw new IllegalArgumentException("Category type mismatch. Operation=" + type + ", Category=" + cat.getType());
        }

        Operation op = Operation.create(type, accountId, amount, date, description, categoryId);
        operations.save(op);

        BigDecimal delta = (type == TransactionType.INCOME) ? amount : amount.negate();
        acc.setBalance(acc.getBalance().add(delta));
        accounts.save(acc);

        return op;
    }

    public List<Operation> list() {
        return operations.findAll();
    }

    public List<Operation> listByAccount(UUID accountId) {
        return operations.findByAccountId(accountId);
    }

    public List<Operation> listByDateRange(LocalDate fromInclusive, LocalDate toInclusive) {
        return operations.findByDateRange(fromInclusive, toInclusive);
    }

    public void delete(UUID operationId) {
        Operation op = operations.findById(operationId)
                .orElseThrow(() -> new IllegalArgumentException("Operation not found: " + operationId));

        BankAccount acc = accounts.findById(op.getBankAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + op.getBankAccountId()));
        BigDecimal amount = op.getAmount();
        BigDecimal delta = (op.getType() == TransactionType.INCOME) ? amount.negate() : amount;
        acc.setBalance(acc.getBalance().add(delta));
        accounts.save(acc);

        operations.deleteById(operationId);
    }
}
