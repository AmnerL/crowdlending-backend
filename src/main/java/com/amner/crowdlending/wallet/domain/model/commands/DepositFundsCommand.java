package com.amner.crowdlending.wallet.domain.model.commands;

import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;

public record DepositFundsCommand(Long userId, Money amount) {}
