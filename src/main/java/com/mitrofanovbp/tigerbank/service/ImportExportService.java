package com.mitrofanovbp.tigerbank.service;

import com.mitrofanovbp.tigerbank.io.FinanceSnapshot;
import com.mitrofanovbp.tigerbank.io.format.SnapshotFormat;
import com.mitrofanovbp.tigerbank.io.format.SnapshotFormatCodec;
import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.repo.BankAccountRepository;
import com.mitrofanovbp.tigerbank.repo.CategoryRepository;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public final class ImportExportService {
    private final BankAccountRepository accounts;
    private final CategoryRepository categories;
    private final OperationRepository operations;
    private final Map<SnapshotFormat, SnapshotFormatCodec> codecs;

    public ImportExportService(
            BankAccountRepository accounts,
            CategoryRepository categories,
            OperationRepository operations,
            List<SnapshotFormatCodec> codecList
    ) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;
        this.codecs = new EnumMap<>(SnapshotFormat.class);
        for (SnapshotFormatCodec c : codecList) {
            this.codecs.put(c.format(), c);
        }
    }

    public FinanceSnapshot snapshotAll() {
        return new FinanceSnapshot(
                accounts.findAll(),
                categories.findAll(),
                operations.findAll()
        );
    }

    public void exportTo(Path path, SnapshotFormat format) {
        SnapshotFormatCodec codec = requireCodec(format);
        String text = codec.serialize(snapshotAll());
        try {
            Files.writeString(path, text);
        } catch (IOException e) {
            throw new IllegalStateException("Export failed: " + path, e);
        }
    }

    public void importFrom(Path path, SnapshotFormat format) {
        SnapshotFormatCodec codec = requireCodec(format);
        try {
            String text = Files.readString(path);
            FinanceSnapshot snapshot = codec.deserialize(text);

            accounts.deleteAll();
            categories.deleteAll();
            operations.deleteAll();

            for (BankAccount a : snapshot.accounts()) accounts.save(a);
            for (Category c : snapshot.categories()) categories.save(c);
            for (Operation o : snapshot.operations()) operations.save(o);
        } catch (IOException e) {
            throw new IllegalStateException("Import failed: " + path, e);
        }
    }

    private SnapshotFormatCodec requireCodec(SnapshotFormat format) {
        SnapshotFormatCodec codec = codecs.get(format);
        if (codec == null) throw new IllegalStateException("No codec for format: " + format);
        return codec;
    }
}
