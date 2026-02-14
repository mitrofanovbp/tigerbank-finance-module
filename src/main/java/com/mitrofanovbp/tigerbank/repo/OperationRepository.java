package com.mitrofanovbp.tigerbank.repo;

import com.mitrofanovbp.tigerbank.model.Operation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperationRepository {
    Operation save(Operation operation);
    Optional<Operation> findById(UUID id);
    List<Operation> findAll();
    List<Operation> findByAccountId(UUID accountId);
    List<Operation> findByDateRange(LocalDate fromInclusive, LocalDate toInclusive);
    void deleteById(UUID id);
    void deleteAll();
}
