package com.tania.fileprocessor.repository;

import com.tania.fileprocessor.model.SalesTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesTransactionRepository extends JpaRepository<SalesTransaction,Long> {
    long countByFileId(Long fileId);
}
