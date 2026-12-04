package com.example.team_expense_manager.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.SettlementSuggestionResponse;
import com.example.team_expense_manager.dto.response.UserBalanceResponse;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SettlementServiceImpl implements SettlementService {

	private final BalanceService balanceService;

	public SettlementServiceImpl(BalanceService balanceService) {
		this.balanceService = balanceService;
	}

	@Override
	public List<SettlementSuggestionResponse> calculateSettlements(Long eventId) {

		// Step 1: Get all member balances for the event
		EventBalanceResponse eventBalance = balanceService.getEventBalances(eventId);

		// Step 2: Create two lists
		List<UserBalanceResponse> creditors = new ArrayList<>();
		List<UserBalanceResponse> debtors = new ArrayList<>();

		// Step 3: Separate creditors and debtors
		for (UserBalanceResponse balance : eventBalance.getMemberBalances()) {

			if (balance.getNetBalance().compareTo(BigDecimal.ZERO) > 0) {
				creditors.add(balance);
			} else if (balance.getNetBalance().compareTo(BigDecimal.ZERO) < 0) {
				debtors.add(balance);
			}
		}

		// Step 4: Create settlement suggestions
		List<SettlementSuggestionResponse> settlements = new ArrayList<>();

		int debtorIndex = 0;
		int creditorIndex = 0;

		// Step 5: Match debtors with creditors
		while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {

			UserBalanceResponse debtor = debtors.get(debtorIndex);
			UserBalanceResponse creditor = creditors.get(creditorIndex);

			// Calculate the amount owed and amount receivable
			BigDecimal debtAmount = debtor.getNetBalance().abs();
			BigDecimal creditAmount = creditor.getNetBalance();

			// Find the smaller amount
			BigDecimal settlementAmount = debtAmount.min(creditAmount);

			// Create settlement response
			SettlementSuggestionResponse suggestion = new SettlementSuggestionResponse();

			suggestion.setFromUserId(debtor.getUserId());
			suggestion.setFromUserName(debtor.getUserName());

			suggestion.setToUserId(creditor.getUserId());
			suggestion.setToUserName(creditor.getUserName());

			suggestion.setAmount(settlementAmount);

			settlements.add(suggestion);

			// Update remaining debt and credit
			debtor.setNetBalance(debtAmount.subtract(settlementAmount).negate());

			creditor.setNetBalance(creditAmount.subtract(settlementAmount));

			// Move to the next debtor if current debt is cleared
			if (debtor.getNetBalance().compareTo(BigDecimal.ZERO) == 0) {
				debtorIndex++;
			}

			// Move to the next creditor if current credit is cleared
			if (creditor.getNetBalance().compareTo(BigDecimal.ZERO) == 0) {
				creditorIndex++;
			}
		}

		// Step 6: Return settlement suggestions
		return settlements;
	}
}