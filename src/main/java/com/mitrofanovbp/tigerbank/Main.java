package com.mitrofanovbp.tigerbank;

import com.mitrofanovbp.tigerbank.io.format.SnapshotFormat;
import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import com.mitrofanovbp.tigerbank.service.*;
import com.mitrofanovbp.tigerbank.util.ScenarioTimer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(Main.class, args);

        AccountService accountService = ctx.getBean(AccountService.class);
        CategoryService categoryService = ctx.getBean(CategoryService.class);
        OperationService operationService = ctx.getBean(OperationService.class);
        AnalyticsService analyticsService = ctx.getBean(AnalyticsService.class);
        ImportExportService importExportService = ctx.getBean(ImportExportService.class);
        BalanceRecalculationService recalculationService = ctx.getBean(BalanceRecalculationService.class);
        ScenarioTimer timer = ctx.getBean(ScenarioTimer.class);

        System.out.println("\nТИГРБАНК — МОДУЛЬ «УЧЕТ ФИНАНСОВ»");
        System.out.println("============================================================");

        BankAccount main = timer.measure("create account", () ->
                accountService.create("Основной счет", BigDecimal.ZERO)
        );

        Category salary = categoryService.create(TransactionType.INCOME, "Зарплата");
        Category cashback = categoryService.create(TransactionType.INCOME, "Кэшбэк");
        Category cafe = categoryService.create(TransactionType.EXPENSE, "Кафе");
        Category health = categoryService.create(TransactionType.EXPENSE, "Здоровье");

        System.out.println("\nСозданы счет и категории:");
        System.out.println("  " + main);
        System.out.println("  " + salary);
        System.out.println("  " + cashback);
        System.out.println("  " + cafe);
        System.out.println("  " + health);

        LocalDate now = LocalDate.now();

        timer.measure("add operations", () -> {
            operationService.addOperation(TransactionType.INCOME, main.getId(), new BigDecimal("150000"), now.minusDays(20), "ЗП", salary.getId());
            operationService.addOperation(TransactionType.INCOME, main.getId(), new BigDecimal("1500"), now.minusDays(10), "Кэшбэк", cashback.getId());
            operationService.addOperation(TransactionType.EXPENSE, main.getId(), new BigDecimal("850"), now.minusDays(9), "Кофе", cafe.getId());
            operationService.addOperation(TransactionType.EXPENSE, main.getId(), new BigDecimal("3200"), now.minusDays(3), "Аптека", health.getId());
        });

        System.out.println("\nБаланс после операций: " + accountService.get(main.getId()).getBalance());

        LocalDate from = now.minusDays(30);
        LocalDate to = now;

        BigDecimal net = analyticsService.netIncome(from, to);
        Map<String, BigDecimal> expByCat = analyticsService.groupByCategory(TransactionType.EXPENSE, from, to);
        Map<String, BigDecimal> incByCat = analyticsService.groupByCategory(TransactionType.INCOME, from, to);

        System.out.println("\nАналитика за период: " + from + " .. " + to);
        System.out.println("  Разница (доходы-расходы): " + net);
        System.out.println("  Доходы по категориям: " + incByCat);
        System.out.println("  Расходы по категориям: " + expByCat);

        Path outDir = Path.of("out");
        outDir.toFile().mkdirs();

        Path json = outDir.resolve("finance.json");
        Path yaml = outDir.resolve("finance.yaml");
        Path csv = outDir.resolve("finance.csv");

        timer.measure("export JSON", () -> importExportService.exportTo(json, SnapshotFormat.JSON));
        timer.measure("export YAML", () -> importExportService.exportTo(yaml, SnapshotFormat.YAML));
        timer.measure("export CSV", () -> importExportService.exportTo(csv, SnapshotFormat.CSV));

        System.out.println("\nЭкспорт выполнен в папку ./out:");
        System.out.println("  " + json);
        System.out.println("  " + yaml);
        System.out.println("  " + csv);

        System.out.println("\nИМИТАЦИЯ ОШИБКИ: вручную портим баланс счета");
        accountService.updateBalance(main.getId(), new BigDecimal("999999"));
        System.out.println("  Баланс сейчас: " + accountService.get(main.getId()).getBalance());

        System.out.println("\nПересчет балансов по операциям...");
        recalculationService.recalculateAll();
        System.out.println("  Баланс после пересчета: " + accountService.get(main.getId()).getBalance());

        System.out.println("\nИмпорт из JSON (перезатирает данные in-memory)...");
        importExportService.importFrom(json, SnapshotFormat.JSON);
        System.out.println("  Счета после импорта: " + accountService.list());
        System.out.println("  Операций после импорта: " + operationService.list().size());

        System.out.println("\nСтатистика времени (ms): " + timer.snapshot());

        System.out.println("\nГОТОВО");
    }
}
