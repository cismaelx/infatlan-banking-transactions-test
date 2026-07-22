package com.infatlan.bankingtransactions.modules.administrators.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;

public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
	
	Optional<Administrator> findByIdAndActiveTrue(Long id);
	
}