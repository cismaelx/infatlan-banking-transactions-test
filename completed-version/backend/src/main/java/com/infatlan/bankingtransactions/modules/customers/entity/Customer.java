package com.infatlan.bankingtransactions.modules.customers.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
@Table(name = "customers")
public class Customer {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 8)
	private String code;
	
	@Column(name = "identity_number", nullable = false, unique = true, length = 15)
	private String identityNumber;
	
	@Column(name = "full_name", nullable = false, length = 150)
	private String fullName;
	
	@Column(name = "phone_number", length = 15)
	private String phoneNumber;
	
	@Column(length = 150)
	private String email;
	
	@Column(length = 250)
	private String address;
	
	@Column(nullable = false)
	private Boolean active;
	
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(name = "updated_at")
	private LocalDateTime updated_at;
	
	@PrePersist
	protected void prePersist() {
		if(active == null)
			active = true;
	}

}