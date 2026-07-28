package com.infatlan.bankingtransactions.modules.customers.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.infatlan.bankingtransactions.modules.customers.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
	
	boolean existsByCode(String code);

	boolean existsByIdentityNumber(String identityNumber);

	boolean existsByIdentityNumberAndIdNot(
			String identityNumber,
			Long id
	);

	List<Customer> findAllByActiveTrueOrderByFullNameAsc();

	Optional<Customer> findByIdAndActiveTrue(Long id);

	@Query(
			"SELECT customer"
			+ "	FROM Customer customer "
			+ "	WHERE("
			+ "		:search IS NULL"
			+ "		OR :search = ''"
			+ " 	OR LOWER(customer.code) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.identityNumber) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.fullName) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.phoneNumber) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " 	OR LOWER(customer.email) LIKE LOWER(CONCAT('%', :search, '%'))"
			+ " )"
			+ " ORDER BY customer.fullName ASC "
	)
	List<Customer> findBySearch(@Param("search") String search);

}
