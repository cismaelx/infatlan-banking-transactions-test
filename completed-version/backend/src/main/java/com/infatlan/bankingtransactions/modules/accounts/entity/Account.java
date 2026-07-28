package com.infatlan.bankingtransactions.modules.accounts.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "accounts")
public class Account {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 8)
	private String code;
	
	@Column(nullable = false)
	private Double ammount;
	
	@Column(name = "registration_date", nullable = false)
	private LocalDateTime registrationDate;
	
	@Column(nullable = false, length = 100)
	private String name;
	
	@Column(length = 250)
	private String description;
	
	@Column(nullable = false)
	private Boolean active;
	
	@PrePersist
	protected void prePersist() {
		registrationDate 	= LocalDateTime.now();
		ammount 			= 0.0;
	}

}