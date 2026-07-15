package com.smartcheck.repository;


import com.smartcheck.entity.DocumentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DocumentTransactionRepository extends JpaRepository<DocumentTransaction, Long> {

    // Custom query fetcher to dynamically pull backlog items for the Bank Operator Dashboard
    List<DocumentTransaction> findByStatus(DocumentTransaction.TransactionStatus status);
}