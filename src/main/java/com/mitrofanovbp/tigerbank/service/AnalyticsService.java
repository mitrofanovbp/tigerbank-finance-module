package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.repo.CategoryRepository;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public final class AnalyticsService {
    private final OperationRepository operations;
    private final CategoryRepository categories;

    public AnalyticsService(OperationRepository operations, CategoryRepository categories) {
        this.operations = operations;
        this.categories = categories;
    }

    public BigDecimal netIncome(LocalDate fromInclusive, LocalDate toInclusive) {
        var ops = operations.findByDateRange(fromInclusive, toInclusive);
        BigDecimal income = sumByType(ops, TransactionType.INCOME);
        BigDecimal expense = sumByType(ops, TransactionType.EXPENSE);
        return income.subtract(expense);
    }

    public Map<String, BigDecimal> groupByCategory(TransactionType type, LocalDate fromInclusive, LocalDate toInclusive) {
        Map<UUID, String> catNames = categories.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        var ops = operations.findByDateRange(fromInclusive, toInclusive).stream()
                .filter(o -> o.getType() == type)
                .toList();

        Map<String, BigDecimal> result = new TreeMap<>();
        for (var op : ops) {
            String name = catNames.getOrDefault(op.getCategoryId(), "UNKNOWN");
            result.put(name, result.getOrDefault(name, BigDecimal.ZERO).add(op.getAmount()));
        }
        return result;
    }

    private static BigDecimal sumByType(java.util.List<Operation> ops, TransactionType type) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Operation op : ops) {
            if (op.getType() == type) sum = sum.add(op.getAmount());
        }
        return sum;
    }
}
