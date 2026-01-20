package com.amner.crowdlending.wallet.domain.model.commands;

import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;

public record ReleaseFundsCommand(Long userId, Money amount, String referenceId) {}
