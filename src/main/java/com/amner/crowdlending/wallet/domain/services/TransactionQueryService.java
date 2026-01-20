package com.amner.crowdlending.wallet.domain.services;

import com.amner.crowdlending.wallet.domain.model.entities.Transaction;
import com.amner.crowdlending.wallet.domain.model.queries.GetTransactionsByReferenceQuery;
import com.amner.crowdlending.wallet.domain.model.queries.GetTransactionsByUserQuery;
import java.util.List;

public interface TransactionQueryService {
  List<Transaction> getTransactionsByUser(GetTransactionsByUserQuery query);

  List<Transaction> getTransactionsByReference(GetTransactionsByReferenceQuery query);
}
