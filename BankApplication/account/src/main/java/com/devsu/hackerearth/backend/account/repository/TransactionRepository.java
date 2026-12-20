package com.devsu.hackerearth.backend.account.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.devsu.hackerearth.backend.account.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

  List<Transaction> findByAccountIdOrderByDateAscIdAsc(Long accountId);

  Optional<Transaction> findFirstByAccountIdOrderByDateDescIdDesc(Long accountId);

  long countByAccountId(Long accountId);

  @Query("SELECT t FROM Transaction t WHERE t.accountId IN "
          + "(SELECT a.id FROM Account a WHERE a.clientId = :clientId) "
          + "AND t.date BETWEEN :dateTransactionStart AND :dateTransactionEnd "
          + "ORDER BY t.date ASC, t.id ASC")
  List<Transaction> findByAccountClientIdAndDateBetween(@Param("clientId") Long clientId,
            @Param("dateTransactionStart") Date dateTransactionStart,
            @Param("dateTransactionEnd") Date dateTransactionEnd);
}
