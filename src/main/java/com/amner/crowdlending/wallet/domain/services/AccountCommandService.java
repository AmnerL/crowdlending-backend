package com.amner.crowdlending.wallet.domain.services;

import com.amner.crowdlending.wallet.domain.model.commands.*;

public interface AccountCommandService {
  void createAccount(CreateAccountCommand command);

  void deposit(DepositFundsCommand command);

  void holdFunds(HoldFundsCommand command);

  void releaseFunds(ReleaseFundsCommand command);

  void transfer(TransferFundsCommand command);
}
