package com.infatlan.bankingtransactions.modules.transactions.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.infatlan.bankingtransactions.modules.transactions.entity.BankTransaction;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
	
	boolean existsByReference(String reference);

	@EntityGraph(attributePaths = {"sourceAccount", "destinationAccount", "performedBy"})
	List<BankTransaction> findAllByOrderByCreatedAtDesc();

	@EntityGraph(attributePaths = {"sourceAccount", "destinationAccount", "performedBy"})
	@Query(
			"SELECT transaction"
			+ " FROM BankTransaction transaction"
			+ " WHERE transaction.id = :id"
	)
	Optional<BankTransaction> findByIdWithDetails(@Param("id") Long id);

	@EntityGraph(attributePaths = {"sourceAccount", "destinationAccount", "performedBy"})
	@Query(
			"SELECT transaction"
			+ " FROM BankTransaction transaction"
			+ " WHERE transaction.sourceAccount.id = :accountId"
			+ " 	OR transaction.destinationAccount.id = :accountId"
			+ " ORDER BY transaction.createdAt DESC"
			
	)
	List<BankTransaction> findAllByAccountId(@Param("accountId") Long accountId);

}