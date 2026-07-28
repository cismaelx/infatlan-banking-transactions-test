package com.infatlan.bankingtransactions.modules.transactions.entity;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.infatlan.bankingtransactions.modules.accounts.entity.Account;
import com.infatlan.bankingtransactions.modules.administrators.entity.Administrator;
import com.infatlan.bankingtransactions.modules.transactions.enums.TransactionType;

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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "bank_transactions")
public class BankTransaction {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 25)
	private String reference;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "transaction_type", nullable = false, length = 20)
	private TransactionType transactionType;
	
	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "source_account_id")
	private Account sourceAccount;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "destination_account_id")
	private Account destinationAccount;
	
	@Column(name = "source_balance_before", precision = 19, scale = 2)
	private BigDecimal sourceBalanceBefore;
	
	@Column(name = "source_balance_after", precision = 19, scale = 2)
	private BigDecimal sourceBalanceAfter;
	
	@Column(name = "destination_balance_before", precision = 19, scale = 2)
	private BigDecimal destinationBalanceBefore;
	
	@Column(name = "destination_balance_after", precision = 19, scale = 2)
	private BigDecimal destinationBalanceAfter;
	
	@Column(length = 500)
	private String description;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "performed_by")
	private Administrator performedBy;
	
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

}