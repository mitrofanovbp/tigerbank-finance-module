package com.mitrofanovbp.tigerbank;

import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.service.*;
import com.mitrofanovbp.tigerbank.repo.BankAccountRepository;
import com.mitrofanovbp.tigerbank.repo.CategoryRepository;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ServiceFlowTest {

    @Autowired AccountService accountService;
    @Autowired CategoryService categoryService;
    @Autowired OperationService operationService;
    @Autowired AnalyticsService analyticsService;
    @Autowired BalanceRecalculationService recalculationService;
    @Autowired BankAccountRepository accountRepo;
    @Autowired CategoryRepository categoryRepo;
    @Autowired OperationRepository operationRepo;

    @BeforeEach
    void clean() {
        // isolate test data between methods
        operationRepo.deleteAll();
        categoryRepo.deleteAll();
        accountRepo.deleteAll();
    }

    @Test
    void operationsUpdateBalance_andRecalcRestores() {
        var acc = accountService.create("Test", BigDecimal.ZERO);
        var salary = categoryService.create(TransactionType.INCOME, "Salary");
        var cafe = categoryService.create(TransactionType.EXPENSE, "Cafe");

        operationService.addOperation(TransactionType.INCOME, acc.getId(), new BigDecimal("1000"), LocalDate.now(), null, salary.getId());
        operationService.addOperation(TransactionType.EXPENSE, acc.getId(), new BigDecimal("250"), LocalDate.now(), null, cafe.getId());

        var after = accountService.get(acc.getId()).getBalance();
        assertEquals(new BigDecimal("750"), after);

        accountService.updateBalance(acc.getId(), new BigDecimal("999"));
        recalculationService.recalculateAll();

        var restored = accountService.get(acc.getId()).getBalance();
        assertEquals(new BigDecimal("750"), restored);
    }

    @Test
    void analyticsNetIncome() {
        var acc = accountService.create("Test2", BigDecimal.ZERO);
        var incomeCat = categoryService.create(TransactionType.INCOME, "Income");
        var expCat = categoryService.create(TransactionType.EXPENSE, "Expense");

        var d1 = LocalDate.now().minusDays(5);
        var d2 = LocalDate.now().minusDays(2);

        operationService.addOperation(TransactionType.INCOME, acc.getId(), new BigDecimal("200"), d1, null, incomeCat.getId());
        operationService.addOperation(TransactionType.EXPENSE, acc.getId(), new BigDecimal("40"), d2, null, expCat.getId());

        var net = analyticsService.netIncome(LocalDate.now().minusDays(10), LocalDate.now());
        assertEquals(new BigDecimal("160"), net);
    }
}
