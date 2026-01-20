package com.amner.crowdlending.wallet.domain.services;

import com.amner.crowdlending.wallet.domain.model.queries.GetBalanceQuery;
import com.amner.crowdlending.wallet.domain.model.valueobjects.Money;

public interface AccountQueryService {
  Money getBalance(GetBalanceQuery query);
}
