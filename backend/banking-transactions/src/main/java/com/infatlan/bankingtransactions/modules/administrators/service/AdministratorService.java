package com.infatlan.bankingtransactions.modules.administrators.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infatlan.bankingtransactions.config.AppProperties;
import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;
import com.infatlan.bankingtransactions.modules.administrators.repository.AdministratorRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdministratorService {
	
	private final AppProperties appProperties;
	private final AdministratorRepository administratorRepository;
	
	public Administrator getDefaultAdministrator() {
		Long administratorID = appProperties.defaultAdministratorId();
		return administratorRepository
				.findByIdAndActiveTrue(administratorID)
				.orElseThrow(() -> new IllegalStateException(
						"Administrador predeterminado con ID: " + administratorID + ", no encontrado o inactivo"
				));
	}
	
	public Administrator getActiveAdministratorByID(Long administratorID) {
		if(administratorID == null)
			throw new IllegalArgumentException("El ID del administrador no puede ser nulo");
		return administratorRepository
				.findByIdAndActiveTrue(administratorID)
				.orElseThrow(() -> new IllegalStateException(
						"El administrador con ID: " + administratorID + ", no encontrado o inactivo"
				));
	}

}