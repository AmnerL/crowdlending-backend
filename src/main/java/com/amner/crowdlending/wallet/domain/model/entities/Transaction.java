package com.amner.crowdlending.wallet.domain.model.entities;

import com.amner.crowdlending.wallet.domain.model.aggregates.Account;
import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;
import com.amner.crowdlending.wallet.domain.model.valueobjects.TransactionType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "transactions", schema = "wallet_schema")
public class Transaction {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private TransactionType type;

  @Embedded private Money amount;

  private String referenceId;

  private Instant createdAt = Instant.now();

  @ManyToOne private Account account;

  protected Transaction() {}

  private Transaction(TransactionType type, Money amount, String referenceId) {
    this.type = type;
    this.amount = amount;
    this.referenceId = referenceId;
    this.createdAt = Instant.now();
  }

  public static Transaction deposit(Money amount) {
    return new Transaction(TransactionType.DEPOSIT, amount, null);
  }

  public static Transaction hold(Money amount, String ref) {
    return new Transaction(TransactionType.INVESTMENT_HOLD, amount, ref);
  }

  public static Transaction release(Money amount, String ref) {
    return new Transaction(TransactionType.INVESTMENT_RELEASE, amount, ref);
  }

  public static Transaction transferOut(Money amount, String ref) {
    return new Transaction(TransactionType.TRANSFER_OUT, amount, ref);
  }

  public static Transaction transferIn(Money amount, String ref) {
    return new Transaction(TransactionType.TRANSFER_IN, amount, ref);
  }

  public void attachTo(Account account) {
    this.account = account;
  }
}
