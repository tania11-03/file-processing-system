package com.tania.fileprocessor.repository;

import com.tania.fileprocessor.model.SalesTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SalesTransactionRepository extends JpaRepository<SalesTransaction,Long> {
    long countByFileId(Long fileId);
    List<SalesTransaction> findByTransactionIdIn(Collection<String> transactionIds);
}
