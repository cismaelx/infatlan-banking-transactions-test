package com.infatlan.bankingtransactions.modules.accounts.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.infatlan.bankingtransactions.modules.accounts.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Long> {
	
	List<Account> findAllByActiveTrueOrderByNameAsc();
	
	Optional<Account> findByIdAndActiveTrue(Long id);

}