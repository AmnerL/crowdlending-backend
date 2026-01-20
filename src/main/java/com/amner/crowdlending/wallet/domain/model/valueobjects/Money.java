package com.amner.crowdlending.wallet.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public record Money(BigDecimal amount) {

  public Money {
    if (amount == null || amount.signum() < 0) {
      throw new IllegalArgumentException("Money cannot be negative");
    }
  }

  public static Money zero() {
    return new Money(BigDecimal.ZERO);
  }

  public Money add(Money other) {
    return new Money(this.amount.add(other.amount));
  }

  public Money subtract(Money other) {
    if (this.amount.compareTo(other.amount) < 0) {
      throw new IllegalArgumentException("Resulting money would be negative");
    }
    return new Money(this.amount.subtract(other.amount));
  }

  public boolean isLessThan(Money other) {
    return this.amount.compareTo(other.amount) < 0;
  }
}
