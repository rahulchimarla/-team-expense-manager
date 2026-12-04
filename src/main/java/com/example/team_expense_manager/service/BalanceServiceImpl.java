package com.example.team_expense_manager.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.UserBalanceResponse;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.Expense;
import com.example.team_expense_manager.entity.ExpenseSplit;
import com.example.team_expense_manager.entity.Settlement;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.enums.SettlementStatus;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.ExpenseSplitRepository;
import com.example.team_expense_manager.repository.SettlementRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class BalanceServiceImpl implements BalanceService {

	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final ExpenseRepository expenseRepository;
	private final ExpenseSplitRepository expenseSplitRepository;
	private final SettlementRepository settlementRepository;

	public BalanceServiceImpl(EventRepository eventRepository, UserRepository userRepository,
			ExpenseRepository expenseRepository, ExpenseSplitRepository expenseSplitRepository,
			SettlementRepository settlementRepository) {

		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
		this.expenseSplitRepository = expenseSplitRepository;
		this.settlementRepository = settlementRepository;
	}

	// GET BALANCES OF ALL EVENT MEMBERS
	@Override
	public EventBalanceResponse getEventBalances(Long eventId) {

		// 1. Verify event exists
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// 2. Retrieve all event members
		List<User> members = userRepository.findByEvents_Id(eventId);

		// 3. Retrieve all expenses belonging to the event
		List<Expense> expenses = expenseRepository.findByEventId(eventId);

		// 4. Retrieve all split records belonging to the event
		List<ExpenseSplit> splits = expenseSplitRepository.findByExpense_Event_Id(eventId);

		// 5. Identify expenses that have split records
		Set<Long> splitExpenseIds = new HashSet<>();

		for (ExpenseSplit split : splits) {
			splitExpenseIds.add(split.getExpense().getId());
		}

		// 6. Initialize member balances
		Map<Long, BigDecimal> totalPaidMap = new HashMap<>();
		Map<Long, BigDecimal> totalShareMap = new HashMap<>();

		for (User member : members) {
			totalPaidMap.put(member.getId(), BigDecimal.ZERO);
			totalShareMap.put(member.getId(), BigDecimal.ZERO);
		}

		// 7. Calculate total paid by each member
		BigDecimal totalExpenseAmount = BigDecimal.ZERO;

		for (Expense expense : expenses) {

			// Count only expenses that have split records
			if (!splitExpenseIds.contains(expense.getId())) {
				continue;
			}

			Long payerId = expense.getPaidBy().getId();

			if (!totalPaidMap.containsKey(payerId)) {
				throw new IllegalStateException("Expense payer is not a member of this event");
			}

			BigDecimal currentPaid = totalPaidMap.get(payerId);

			totalPaidMap.put(payerId, currentPaid.add(expense.getAmount()));

			totalExpenseAmount = totalExpenseAmount.add(expense.getAmount());
		}

		// 8. Calculate total share of each member
		for (ExpenseSplit split : splits) {

			Long userId = split.getUser().getId();

			if (!totalShareMap.containsKey(userId)) {
				throw new IllegalStateException("Expense split user is not a member of this event");
			}

			BigDecimal currentShare = totalShareMap.get(userId);

			totalShareMap.put(userId, currentShare.add(split.getShareAmount()));
		}

		// 9. Retrieve completed settlements for this event
		List<Settlement> completedSettlements = settlementRepository.findByEventIdAndStatus(eventId,
				SettlementStatus.COMPLETED);

		// 10. Initialize settlement payment maps
		Map<Long, BigDecimal> settlementPaidMap = new HashMap<>();
		Map<Long, BigDecimal> settlementReceivedMap = new HashMap<>();

		for (User member : members) {

			settlementPaidMap.put(member.getId(), BigDecimal.ZERO);
			settlementReceivedMap.put(member.getId(), BigDecimal.ZERO);
		}

		// 11. Calculate completed settlement amounts
		for (Settlement settlement : completedSettlements) {

			Long fromUserId = settlement.getFromUser().getId();
			Long toUserId = settlement.getToUser().getId();

			if (!settlementPaidMap.containsKey(fromUserId) || !settlementReceivedMap.containsKey(toUserId)) {

				throw new IllegalStateException("Settlement user is not a member of this event");
			}

			// Amount paid by the debtor
			BigDecimal currentPaid = settlementPaidMap.get(fromUserId);

			settlementPaidMap.put(fromUserId, currentPaid.add(settlement.getAmount()));

			// Amount received by the creditor
			BigDecimal currentReceived = settlementReceivedMap.get(toUserId);

			settlementReceivedMap.put(toUserId, currentReceived.add(settlement.getAmount()));
		}

		// 12. Generate individual member balance responses
		List<UserBalanceResponse> memberBalances = new ArrayList<>();

		for (User member : members) {

			Long userId = member.getId();

			BigDecimal totalPaid = totalPaidMap.get(userId);
			BigDecimal totalShare = totalShareMap.get(userId);

			BigDecimal settlementPaid = settlementPaidMap.get(userId);

			BigDecimal settlementReceived = settlementReceivedMap.get(userId);

			// Original balance from expenses
			BigDecimal netBalance = totalPaid.subtract(totalShare);

			// Adjust balance using completed settlements
			netBalance = netBalance.add(settlementPaid).subtract(settlementReceived);

			String status;

			if (netBalance.compareTo(BigDecimal.ZERO) > 0) {
				status = "GETS_BACK";
			} else if (netBalance.compareTo(BigDecimal.ZERO) < 0) {
				status = "OWES";
			} else {
				status = "SETTLED";
			}

			UserBalanceResponse response = new UserBalanceResponse();

			response.setUserId(userId);
			response.setUserName(member.getFullName());
			response.setTotalPaid(totalPaid);
			response.setTotalShare(totalShare);
			response.setNetBalance(netBalance);
			response.setStatus(status);

			memberBalances.add(response);
		}

		// 13. Generate event balance response
		EventBalanceResponse eventResponse = new EventBalanceResponse();

		eventResponse.setEventId(event.getId());
		eventResponse.setEventName(event.getEventName());
		eventResponse.setTotalExpenseAmount(totalExpenseAmount);
		eventResponse.setMemberBalances(memberBalances);

		return eventResponse;
	}

	// GET BALANCE OF ONE USER IN AN EVENT
	@Override
	public UserBalanceResponse getUserBalance(Long eventId, Long userId) {

		// 1. Verify user exists
		userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		// 2. Calculate all event member balances
		EventBalanceResponse eventResponse = getEventBalances(eventId);

		// 3. Find the requested user's balance
		for (UserBalanceResponse balance : eventResponse.getMemberBalances()) {

			if (balance.getUserId().equals(userId)) {
				return balance;
			}
		}

		throw new ResourceNotFoundException("User is not a member of event ID: " + eventId);
	}
}