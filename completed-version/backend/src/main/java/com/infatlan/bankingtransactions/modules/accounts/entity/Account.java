package com.infatlan.bankingtransactions.modules.accounts.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.infatlan.bankingtransactions.modules.accounts.enums.AccountCurrency;
import com.infatlan.bankingtransactions.modules.accounts.enums.AccountType;
import com.infatlan.bankingtransactions.modules.customers.entity.Customer;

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
	
	@Column(name = "account_number", nullable = false, unique = true, length = 20)
	private String accountNumber;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "account_type", nullable = false, length = 20)
	private AccountType accountType;
	
	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "account_currency", nullable = false, length = 3)
	private AccountCurrency accountCurrency;
	
	@Column(length = 250)
	private String description;
	
	@Column(nullable = false)
	private Boolean active;

	@Column(nullable = false, unique = true, length = 8)
	private String code;
	
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(name = "updated_at")
	private LocalDateTime updated_at;
	
	@PrePersist
	protected void prePersist() {
		if(balance == null)
			balance = BigDecimal.ZERO;
		
		if(accountCurrency == null)
			accountCurrency = AccountCurrency.HNL;
		
		if(active == null)
			active = true;
	}

}