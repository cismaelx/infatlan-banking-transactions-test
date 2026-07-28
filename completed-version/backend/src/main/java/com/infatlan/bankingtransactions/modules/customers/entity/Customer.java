package com.infatlan.bankingtransactions.modules.customers.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Table(name = "customers")
public class Customer {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 8)
	private String code;
	
	@Column(name = "identity_number", nullable = false, unique = true, length = 14)
	private String identityNumber;
	
	@Column(name = "full_name", nullable = false, length = 150)
	private String fullName;
	
	@Column(name = "phone_number", length = 15)
	private String phoneNumber;
	
	@Column(length = 100)
	private String email;
	
	@Column(length = 250)
	private String address;
	
	@Column(name = "registration_date", nullable = false)
	private LocalDateTime registrationDate;
	
	@Column(nullable = false)
	private Boolean active;

}