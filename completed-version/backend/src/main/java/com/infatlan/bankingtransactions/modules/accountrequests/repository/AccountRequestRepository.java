package com.infatlan.bankingtransactions.modules.accountrequests.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.infatlan.bankingtransactions.modules.accountrequests.entity.AccountRequest;
import com.infatlan.bankingtransactions.modules.accountrequests.enums.AccountStatus;

public interface AccountRequestRepository extends JpaRepository<AccountRequest, Long>{
	
	boolean existsByCode(String code);
	
	List<AccountRequest> findAllByCustomerIdOrderByRequestDateDesc(Long customerId);
	
	@Query(
			"SELECT accountRequest"
			+ " FROM AccountRequest accountRequest"
			+ " JOIN FETCH accountRequest.registeredBy administrator"
			+ " JOIN FETCH accountRequest.customer customer"
			+ " JOIN FETCH accountRequest.account account"
			+ " WHERE("
			+ "		:search IS NULL"
			+ "		OR :search = ''"
			+ "		OR LOWER(accountRequest.code) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.code) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.fullName) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.identityNumber) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(account.code) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(account.name) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " )"
			+ " AND("
			+ "		:status IS NULL"
			+ "		OR accountRequest.status = :status"
			+ " )"
			+ " ORDER BY accountRequest.requestDate DESC"
	)
	List<AccountRequest> findAllBySearchAndStatus(
			@Param("search") String search, 
			@Param("status") AccountStatus status
	);

}