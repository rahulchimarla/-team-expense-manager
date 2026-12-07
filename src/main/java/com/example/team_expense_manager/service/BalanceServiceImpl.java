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
	private final EventAuthorizationService eventAuthorizationService;

	public BalanceServiceImpl(EventRepository eventRepository, UserRepository userRepository,
			ExpenseRepository expenseRepository, ExpenseSplitRepository expenseSplitRepository,
			SettlementRepository settlementRepository, EventAuthorizationService eventAuthorizationService) {

		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
		this.expenseSplitRepository = expenseSplitRepository;
		this.settlementRepository = settlementRepository;
		this.eventAuthorizationService = eventAuthorizationService;
	}

	// GET BALANCES OF ALL EVENT MEMBERS
	@Override
	public EventBalanceResponse getEventBalances(Long eventId) {

		// 1. Verify logged-in user belongs to this event
		eventAuthorizationService.checkEventMembership(eventId);

		// 2. Verify event exists
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// 3. Retrieve all event members
		List<User> members = userRepository.findByEvents_Id(eventId);

		// 4. Retrieve all expenses belonging to the event
		List<Expense> expenses = expenseRepository.findByEventId(eventId);

		// 5. Retrieve all split records belonging to the event
		List<ExpenseSplit> splits = expenseSplitRepository.findByExpense_Event_Id(eventId);

		// 6. Identify expenses that have split records
		Set<Long> splitExpenseIds = new HashSet<>();

		for (ExpenseSplit split : splits) {
			splitExpenseIds.add(split.getExpense().getId());
		}

		// 7. Initialize member balances
		Map<Long, BigDecimal> totalPaidMap = new HashMap<>();
		Map<Long, BigDecimal> totalShareMap = new HashMap<>();

		for (User member : members) {
			totalPaidMap.put(member.getId(), BigDecimal.ZERO);
			totalShareMap.put(member.getId(), BigDecimal.ZERO);
		}

		// 8. Calculate total paid by each member
		BigDecimal totalExpenseAmount = BigDecimal.ZERO;

		for (Expense expense : expenses) {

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

		// 9. Calculate total share of each member
		for (ExpenseSplit split : splits) {

			Long userId = split.getUser().getId();

			if (!totalShareMap.containsKey(userId)) {
				throw new IllegalStateException("Expense split user is not a member of this event");
			}

			BigDecimal currentShare = totalShareMap.get(userId);

			totalShareMap.put(userId, currentShare.add(split.getShareAmount()));
		}

		// 10. Retrieve completed settlements
		List<Settlement> completedSettlements = settlementRepository.findByEventIdAndStatus(eventId,
				SettlementStatus.COMPLETED);

		// 11. Initialize settlement payment maps
		Map<Long, BigDecimal> settlementPaidMap = new HashMap<>();
		Map<Long, BigDecimal> settlementReceivedMap = new HashMap<>();

		for (User member : members) {
			settlementPaidMap.put(member.getId(), BigDecimal.ZERO);
			settlementReceivedMap.put(member.getId(), BigDecimal.ZERO);
		}

		// 12. Calculate completed settlement amounts
		for (Settlement settlement : completedSettlements) {

			Long fromUserId = settlement.getFromUser().getId();
			Long toUserId = settlement.getToUser().getId();

			if (!settlementPaidMap.containsKey(fromUserId) || !settlementReceivedMap.containsKey(toUserId)) {

				throw new IllegalStateException("Settlement user is not a member of this event");
			}

			BigDecimal currentPaid = settlementPaidMap.get(fromUserId);

			settlementPaidMap.put(fromUserId, currentPaid.add(settlement.getAmount()));

			BigDecimal currentReceived = settlementReceivedMap.get(toUserId);

			settlementReceivedMap.put(toUserId, currentReceived.add(settlement.getAmount()));
		}

		// 13. Generate individual member balance responses
		List<UserBalanceResponse> memberBalances = new ArrayList<>();

		for (User member : members) {

			Long userId = member.getId();

			BigDecimal totalPaid = totalPaidMap.get(userId);
			BigDecimal totalShare = totalShareMap.get(userId);

			BigDecimal settlementPaid = settlementPaidMap.get(userId);
			BigDecimal settlementReceived = settlementReceivedMap.get(userId);

			BigDecimal netBalance = totalPaid.subtract(totalShare);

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

		// 14. Generate event balance response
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

		// 1. Verify logged-in user belongs to this event
		eventAuthorizationService.checkEventMembership(eventId);

		// 2. Verify requested user exists
		userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		// 3. Calculate all event member balances
		EventBalanceResponse eventResponse = getEventBalances(eventId);

		// 4. Find the requested user's balance
		for (UserBalanceResponse balance : eventResponse.getMemberBalances()) {

			if (balance.getUserId().equals(userId)) {
				return balance;
			}
		}

		throw new ResourceNotFoundException("User is not a member of event ID: " + eventId);
	}
}