package com.mitrofanovbp.tigerbank.repo.inmemory;

import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.repo.OperationRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public final class InMemoryOperationRepository implements OperationRepository {
    private final Map<UUID, Operation> storage = new ConcurrentHashMap<>();

    @Override
    public Operation save(Operation operation) {
        storage.put(operation.getId(), operation);
        return operation;
    }

    @Override
    public Optional<Operation> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Operation> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Operation> findByAccountId(UUID accountId) {
        return storage.values().stream()
                .filter(o -> o.getBankAccountId().equals(accountId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Operation> findByDateRange(LocalDate fromInclusive, LocalDate toInclusive) {
        return storage.values().stream()
                .filter(o -> !o.getDate().isBefore(fromInclusive) && !o.getDate().isAfter(toInclusive))
                .sorted(Comparator.comparing(Operation::getDate))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }
}
