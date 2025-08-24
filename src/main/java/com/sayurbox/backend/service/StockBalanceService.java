package com.sayurbox.backend.service;

import com.sayurbox.backend.persistence.dao.InvStockBalanceDao;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvStockBalance;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockBalanceService extends BaseService {
	@Autowired
	private InvStockBalanceDao dao;

	public void save(InvStockBalance stockBalance) {
		dao.save(stockBalance);
	}
	public void saveAll(List<InvStockBalance> list){ dao.saveAll(list);}

	public InvStockBalance save(InvInventoryHistory history, InvInventorySummaries summariesSource, InvInventorySummaries summariesDestination,
					 Double previousQtyAreaSource, Double afterQtyAreaSource, Double previousQtyAreaDestination, Double afterQtyAreaDestination,
					 String codeTransaction, String email) {
		Double fromToQty = history != null ? history.getQty() : null;

		// save the stock balance
		var stockBalance = new InvStockBalance();
		stockBalance.setHistory(history);
		stockBalance.setSummariesSource(summariesSource);
		stockBalance.setSummariesDestination(summariesDestination);
		stockBalance.setPreviousQtyAreaSource(previousQtyAreaSource);
		stockBalance.setAfterQtyAreaSource(afterQtyAreaSource);
		stockBalance.setPreviousQtyAreaDestination(previousQtyAreaDestination);
		stockBalance.setAfterQtyAreaDestination(afterQtyAreaDestination);
		stockBalance.setFromToQty(fromToQty);
		stockBalance.setCodeTransaction(codeTransaction);
		stockBalance.setCreatedBy(email);
		stockBalance.setCreatedAt(Utilities.getCurrentDateTime());
		stockBalance.setUpdatedBy(email);
		stockBalance.setUpdatedAt(Utilities.getCurrentDateTime());
		this.save(stockBalance);

		return stockBalance;
	}
}
