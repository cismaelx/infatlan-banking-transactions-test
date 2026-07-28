package com.infatlan.bankingtransactions.modules.accountrequests.entity;

import java.time.LocalDateTime;

import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;
import com.infatlan.bankingtransactions.modules.accountrequests.enums.AccountStatus;
import com.infatlan.bankingtransactions.modules.accounts.entity.Account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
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
@Table(name = "account_requests")
public class AccountRequest {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 8)
	private String code;
	
	@Column(name = "request_date", nullable = false)
	private LocalDateTime requestDate;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AccountStatus status;
	
	@Column(length = 500)
	private String observations;
	
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "registered_by", nullable = false)
	private Administrator registeredBy;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "account_id", nullable = false)
	private Account account;
	
	@PrePersist
	protected void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		
		requestDate 	= now;
		updatedAt 		= now;
		status 			= AccountStatus.PENDING;
	}
	
	@PreUpdate
	protected void preUpdate() {
		updatedAt = LocalDateTime.now();
	}

}