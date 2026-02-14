package com.mitrofanovbp.tigerbank.io;

import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.Operation;

import java.util.List;

public record FinanceSnapshot(
        List<BankAccount> accounts,
        List<Category> categories,
        List<Operation> operations
) { }
