package com.example.team_expense_manager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.EventDashboardResponse;
import com.example.team_expense_manager.dto.response.ExpenseCategoryAnalyticsResponse;
import com.example.team_expense_manager.dto.response.MemberExpenseAnalyticsResponse;
import com.example.team_expense_manager.dto.response.SettlementDashboardAnalyticsResponse;

import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.Expense;
import com.example.team_expense_manager.entity.Settlement;
import com.example.team_expense_manager.entity.User;

import com.example.team_expense_manager.enums.SettlementStatus;

import com.example.team_expense_manager.exception.ResourceNotFoundException;

import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.SettlementRepository;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

	private final EventRepository eventRepository;
	private final ExpenseRepository expenseRepository;
	private final SettlementRepository settlementRepository;
	private final BalanceService balanceService;

	public DashboardServiceImpl(EventRepository eventRepository, ExpenseRepository expenseRepository,
			SettlementRepository settlementRepository, BalanceService balanceService) {

		this.eventRepository = eventRepository;
		this.expenseRepository = expenseRepository;
		this.settlementRepository = settlementRepository;
		this.balanceService = balanceService;
	}

	@Override
	public EventDashboardResponse getEventDashboard(Long eventId) {

		// 1. Find event
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// 2. Retrieve expenses and settlements
		List<Expense> expenses = expenseRepository.findByEventId(eventId);
		List<Settlement> settlements = settlementRepository.findByEventId(eventId);

		// 3. Initialize expense statistics
		BigDecimal totalExpenseAmount = BigDecimal.ZERO;
		BigDecimal largestExpenseAmount = BigDecimal.ZERO;
		BigDecimal smallestExpenseAmount = BigDecimal.ZERO;

		// 4. Calculate expense statistics
		for (Expense expense : expenses) {

			BigDecimal amount = expense.getAmount();

			totalExpenseAmount = totalExpenseAmount.add(amount);

			if (largestExpenseAmount.compareTo(amount) < 0) {
				largestExpenseAmount = amount;
			}

			if (smallestExpenseAmount.equals(BigDecimal.ZERO) || smallestExpenseAmount.compareTo(amount) > 0) {

				smallestExpenseAmount = amount;
			}
		}

		// 5. Calculate average expense
		BigDecimal averageExpenseAmount = BigDecimal.ZERO;

		if (!expenses.isEmpty()) {

			averageExpenseAmount = totalExpenseAmount.divide(BigDecimal.valueOf(expenses.size()), 2,
					RoundingMode.HALF_UP);
		}

		// 6. Calculate expense category analytics
		Map<String, ExpenseCategoryAnalyticsResponse> categoryMap = new LinkedHashMap<>();

		for (Expense expense : expenses) {

			String category = expense.getCategory().name();
			BigDecimal amount = expense.getAmount();

			ExpenseCategoryAnalyticsResponse categoryResponse = categoryMap.get(category);

			if (categoryResponse == null) {

				categoryResponse = new ExpenseCategoryAnalyticsResponse();

				categoryResponse.setCategory(category);
				categoryResponse.setExpenseCount(0);
				categoryResponse.setTotalAmount(BigDecimal.ZERO);

				categoryMap.put(category, categoryResponse);
			}

			categoryResponse.setExpenseCount(categoryResponse.getExpenseCount() + 1);

			categoryResponse.setTotalAmount(categoryResponse.getTotalAmount().add(amount));
		}

		// 7. Calculate category percentages
		List<ExpenseCategoryAnalyticsResponse> categoryAnalytics = new ArrayList<>(categoryMap.values());

		for (ExpenseCategoryAnalyticsResponse category : categoryAnalytics) {

			BigDecimal percentage = BigDecimal.ZERO;

			if (totalExpenseAmount.compareTo(BigDecimal.ZERO) > 0) {

				percentage = category.getTotalAmount().multiply(BigDecimal.valueOf(100)).divide(totalExpenseAmount, 2,
						RoundingMode.HALF_UP);
			}

			category.setPercentage(percentage);
		}

		// 8. Calculate member expense analytics
		Map<Long, MemberExpenseAnalyticsResponse> memberMap = new LinkedHashMap<>();

		// Initialize all event members
		for (User user : event.getMembers()) {

			MemberExpenseAnalyticsResponse memberResponse = new MemberExpenseAnalyticsResponse();

			memberResponse.setUserId(user.getId());
			memberResponse.setUserName(user.getFullName());
			memberResponse.setExpenseCount(0);
			memberResponse.setTotalPaid(BigDecimal.ZERO);
			memberResponse.setContributionPercentage(BigDecimal.ZERO);

			memberMap.put(user.getId(), memberResponse);
		}

		// Calculate expenses paid by each member
		for (Expense expense : expenses) {

			User paidBy = expense.getPaidBy();

			MemberExpenseAnalyticsResponse memberResponse = memberMap.get(paidBy.getId());

			if (memberResponse != null) {

				memberResponse.setExpenseCount(memberResponse.getExpenseCount() + 1);

				memberResponse.setTotalPaid(memberResponse.getTotalPaid().add(expense.getAmount()));
			}
		}

		// Calculate contribution percentages
		List<MemberExpenseAnalyticsResponse> memberExpenseAnalytics = new ArrayList<>(memberMap.values());

		for (MemberExpenseAnalyticsResponse member : memberExpenseAnalytics) {

			BigDecimal contributionPercentage = BigDecimal.ZERO;

			if (totalExpenseAmount.compareTo(BigDecimal.ZERO) > 0) {

				contributionPercentage = member.getTotalPaid().multiply(BigDecimal.valueOf(100))
						.divide(totalExpenseAmount, 2, RoundingMode.HALF_UP);
			}

			member.setContributionPercentage(contributionPercentage);
		}

		// 9. Initialize settlement statistics
		int totalSettlements = settlements.size();

		int pendingSettlementCount = 0;
		int completedSettlementCount = 0;

		BigDecimal totalSettlementAmount = BigDecimal.ZERO;
		BigDecimal pendingSettlementAmount = BigDecimal.ZERO;
		BigDecimal completedSettlementAmount = BigDecimal.ZERO;

		// New settlement analytics variables
		BigDecimal largestSettlementAmount = BigDecimal.ZERO;
		BigDecimal smallestSettlementAmount = BigDecimal.ZERO;

		// 10. Calculate settlement statistics
		for (Settlement settlement : settlements) {

			BigDecimal amount = settlement.getAmount();

			totalSettlementAmount = totalSettlementAmount.add(amount);

			// Calculate largest settlement
			if (largestSettlementAmount.compareTo(amount) < 0) {
				largestSettlementAmount = amount;
			}

			// Calculate smallest settlement
			if (smallestSettlementAmount.equals(BigDecimal.ZERO) || smallestSettlementAmount.compareTo(amount) > 0) {

				smallestSettlementAmount = amount;
			}

			if (settlement.getStatus() == SettlementStatus.PENDING) {

				pendingSettlementCount++;

				pendingSettlementAmount = pendingSettlementAmount.add(amount);

			} else if (settlement.getStatus() == SettlementStatus.COMPLETED) {

				completedSettlementCount++;

				completedSettlementAmount = completedSettlementAmount.add(amount);
			}
		}

		// 11. Calculate average settlement amount
		BigDecimal averageSettlementAmount = BigDecimal.ZERO;

		if (totalSettlements > 0) {

			averageSettlementAmount = totalSettlementAmount.divide(BigDecimal.valueOf(totalSettlements), 2,
					RoundingMode.HALF_UP);
		}

		// 12. Calculate settlement completion percentage
		BigDecimal completionPercentage = BigDecimal.ZERO;

		if (totalSettlements > 0) {

			completionPercentage = BigDecimal.valueOf(completedSettlementCount).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalSettlements), 2, RoundingMode.HALF_UP);
		}

		// 13. Prepare settlement analytics response
		SettlementDashboardAnalyticsResponse settlementAnalytics = new SettlementDashboardAnalyticsResponse();

		settlementAnalytics.setTotalSettlementCount(totalSettlements);
		settlementAnalytics.setPendingSettlementCount(pendingSettlementCount);
		settlementAnalytics.setCompletedSettlementCount(completedSettlementCount);

		settlementAnalytics.setTotalSettlementAmount(totalSettlementAmount);
		settlementAnalytics.setAverageSettlementAmount(averageSettlementAmount);
		settlementAnalytics.setLargestSettlementAmount(largestSettlementAmount);
		settlementAnalytics.setSmallestSettlementAmount(smallestSettlementAmount);
		settlementAnalytics.setCompletionPercentage(completionPercentage);

		// 14. Retrieve member balances
		EventBalanceResponse eventBalance = balanceService.getEventBalances(eventId);

		// 15. Prepare dashboard response
		EventDashboardResponse response = new EventDashboardResponse();

		response.setEventId(event.getId());
		response.setEventName(event.getEventName());

		response.setTotalMembers(event.getMembers().size());

		response.setTotalExpenses(expenses.size());
		response.setTotalExpenseAmount(totalExpenseAmount);
		response.setAverageExpenseAmount(averageExpenseAmount);
		response.setLargestExpenseAmount(largestExpenseAmount);
		response.setSmallestExpenseAmount(smallestExpenseAmount);

		response.setCategoryAnalytics(categoryAnalytics);
		response.setMemberExpenseAnalytics(memberExpenseAnalytics);

		response.setTotalSettlements(totalSettlements);
		response.setPendingSettlementCount(pendingSettlementCount);
		response.setCompletedSettlementCount(completedSettlementCount);

		response.setTotalSettlementAmount(totalSettlementAmount);
		response.setPendingSettlementAmount(pendingSettlementAmount);
		response.setCompletedSettlementAmount(completedSettlementAmount);

		// New settlement analytics
		response.setSettlementAnalytics(settlementAnalytics);

		response.setMemberBalances(eventBalance.getMemberBalances());

		return response;
	}
}