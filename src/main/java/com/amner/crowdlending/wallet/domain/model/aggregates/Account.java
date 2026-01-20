package com.amner.crowdlending.wallet.domain.model.aggregates;

import com.amner.crowdlending.wallet.domain.model.entities.Transaction;
import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts", schema = "wallet_schema")
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;

  @Embedded private Money balance;

  @Version private Long version;

  @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Transaction> transactions = new ArrayList<>();

  protected Account() {}

  public Account(Long userId) {
    this.userId = userId;
    this.balance = Money.zero();
  }

  public static Account create(Long userId) {
    return new Account(userId);
  }

  public void deposit(Money amount) {
    balance = balance.add(amount);
    register(Transaction.deposit(amount));
  }

  public void hold(Money amount, String referenceId) {
    ensureSufficientFunds(amount);
    balance = balance.subtract(amount);
    register(Transaction.hold(amount, referenceId));
  }

  public void release(Money amount, String referenceId) {
    balance = balance.add(amount);
    register(Transaction.release(amount, referenceId));
  }

  public void transferOut(Money amount, String referenceId) {
    ensureSufficientFunds(amount);
    balance = balance.subtract(amount);
    register(Transaction.transferOut(amount, referenceId));
  }

  public void transferIn(Money amount, String referenceId) {
    balance = balance.add(amount);
    register(Transaction.transferIn(amount, referenceId));
  }

  private void ensureSufficientFunds(Money amount) {
    if (balance.isLessThan(amount)) {
      throw new IllegalStateException("Insufficient funds");
    }
  }

  private void register(Transaction transaction) {
    transaction.attachTo(this);
    transactions.add(transaction);
  }

  public Long getId() {
    return id;
  }

  public Money getBalance() {
    return balance;
  }

  public Long getUserId() {
    return userId;
  }

  public long getVersion() {
    return version;
  }

  public List<Transaction> getTransactions() {
    return transactions;
  }
}
