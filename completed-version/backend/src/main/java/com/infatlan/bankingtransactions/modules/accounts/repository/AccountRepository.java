package com.infatlan.bankingtransactions.modules.accounts.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.infatlan.bankingtransactions.modules.accounts.entity.Account;

import jakarta.persistence.LockModeType;

public interface AccountRepository extends JpaRepository<Account, Long> {
	
	boolean existsByAccountNumber(String accountNumber);
	
	@EntityGraph(attributePaths = "customer")
	List<Account> findAllByOrderByCreatedAtDesc();
	
	@EntityGraph(attributePaths = "customer")
	List<Account> findAllByCustomer_IdOrderByCreatedAtDesc(Long customerId);
	
	@EntityGraph(attributePaths = "customer")
	@Query(
			"SELECT account"
			+ " FROM Account account"
			+ " WHERE account.id = :id"
	)
	Optional<Account> findByIdWithCustomer(@Param("id") Long id);
	
	Optional<Account> findByIdAndActiveTrue(Long id);
	
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query(			
			"SELECT account"
			+ " FROM Account account"
			+ " WHERE account.id = :id "
	)
	Optional<Account> findByIdForUpdate(@Param("id") Long id);

}