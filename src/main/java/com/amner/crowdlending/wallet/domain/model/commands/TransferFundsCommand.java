package com.amner.crowdlending.wallet.domain.model.commands;

import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;

public record TransferFundsCommand(
    Long fromUserId, Long toUserId, Money amount, String referenceId) {}
