package com.example.team_expense_manager.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.CustomSplitParticipantRequest;
import com.example.team_expense_manager.dto.request.CustomSplitRequest;
import com.example.team_expense_manager.dto.request.EqualSplitRequest;
import com.example.team_expense_manager.dto.request.UpdateExpenseSplitRequest;

import com.example.team_expense_manager.dto.response.CustomSplitResponse;
import com.example.team_expense_manager.dto.response.EqualSplitResponse;
import com.example.team_expense_manager.dto.response.ExpenseSplitResponse;
import com.example.team_expense_manager.dto.response.UserExpenseSplitResponse;

import com.example.team_expense_manager.entity.Expense;
import com.example.team_expense_manager.entity.ExpenseSplit;
import com.example.team_expense_manager.entity.User;

import com.example.team_expense_manager.exception.ResourceNotFoundException;

import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.ExpenseSplitRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class ExpenseSplitServiceImpl implements ExpenseSplitService {

	private final ExpenseRepository expenseRepository;
	private final ExpenseSplitRepository expenseSplitRepository;
	private final UserRepository userRepository;
	private final EventAuthorizationService eventAuthorizationService;

	// Constructor Injection
	public ExpenseSplitServiceImpl(ExpenseRepository expenseRepository, ExpenseSplitRepository expenseSplitRepository,
			UserRepository userRepository, EventAuthorizationService eventAuthorizationService) {

		this.expenseRepository = expenseRepository;
		this.expenseSplitRepository = expenseSplitRepository;
		this.userRepository = userRepository;
		this.eventAuthorizationService = eventAuthorizationService;
	}

	// =====================================================
	// HELPER METHOD: FIND EXPENSE AND CHECK ACCESS
	// =====================================================

	private Expense findExpenseAndCheckAccess(Long expenseId) {

		Expense expense = expenseRepository.findById(expenseId)
				.orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + expenseId));

		// Verify that the logged-in user belongs to the expense's event
		eventAuthorizationService.checkEventMembership(expense.getEvent().getId());

		return expense;
	}

	// =====================================================
	// EQUAL EXPENSE SPLITTING
	// =====================================================

	@Override
	@Transactional
	public List<EqualSplitResponse> splitExpenseEqually(Long expenseId, EqualSplitRequest request) {

		// 1. Validate request object
		if (request == null) {
			throw new IllegalArgumentException("Split request is required");
		}

		// 2. Find expense and verify event membership
		Expense expense = findExpenseAndCheckAccess(expenseId);

		// 3. Retrieve participant IDs
		List<Long> userIds = request.getUserIds();

		// 4. Validate participants
		if (userIds == null || userIds.isEmpty()) {
			throw new IllegalArgumentException("At least one participant is required");
		}

		// 5. Prevent duplicate participants
		if (userIds.stream().distinct().count() != userIds.size()) {
			throw new IllegalArgumentException("Duplicate participant IDs are not allowed");
		}

		// 6. Prevent splitting the same expense twice
		if (expenseSplitRepository.existsByExpenseId(expenseId)) {
			throw new IllegalArgumentException("This expense has already been split");
		}

		// 7. Retrieve users
		List<User> users = userRepository.findAllById(userIds);

		if (users.size() != userIds.size()) {
			throw new ResourceNotFoundException("One or more participants were not found");
		}

		// 8. Create user map and validate event membership
		Map<Long, User> userMap = new HashMap<>();

		for (User user : users) {

			userMap.put(user.getId(), user);

			boolean isMember = expense.getEvent().getMembers().stream()
					.anyMatch(member -> member.getId().equals(user.getId()));

			if (!isMember) {
				throw new IllegalArgumentException("User ID " + user.getId() + " is not a member of this event");
			}
		}

		// 9. Validate expense amount
		BigDecimal amount = expense.getAmount();

		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {

			throw new IllegalArgumentException("Expense amount must be greater than zero");
		}

		// 10. Convert amount into paise
		long totalPaise = amount.movePointRight(2).longValueExact();

		int participantCount = userIds.size();

		// 11. Ensure every participant receives at least one paisa
		if (totalPaise < participantCount) {
			throw new IllegalArgumentException("Expense amount must provide at least one paisa per participant");
		}

		// 12. Calculate base share and remaining paise
		long baseShare = totalPaise / participantCount;
		long remainingPaise = totalPaise % participantCount;

		// 13. Prepare collections
		List<ExpenseSplit> splits = new ArrayList<>();
		List<EqualSplitResponse> responses = new ArrayList<>();

		// 14. Calculate equal shares
		for (int i = 0; i < participantCount; i++) {

			User user = userMap.get(userIds.get(i));

			long sharePaise = baseShare;

			if (i < remainingPaise) {
				sharePaise++;
			}

			BigDecimal shareAmount = BigDecimal.valueOf(sharePaise, 2);

			// Create split entity
			ExpenseSplit expenseSplit = new ExpenseSplit();

			expenseSplit.setExpense(expense);
			expenseSplit.setUser(user);
			expenseSplit.setShareAmount(shareAmount);

			splits.add(expenseSplit);

			// Create response
			EqualSplitResponse response = new EqualSplitResponse();

			response.setUserId(user.getId());
			response.setUserName(user.getFullName());
			response.setShareAmount(shareAmount);

			responses.add(response);
		}

		// 15. Save split records
		expenseSplitRepository.saveAll(splits);

		return responses;
	}

	// =====================================================
	// CUSTOM EXPENSE SPLITTING
	// =====================================================

	@Override
	@Transactional
	public List<CustomSplitResponse> splitExpenseCustom(Long expenseId, CustomSplitRequest request) {

		// 1. Find expense and verify event membership
		Expense expense = findExpenseAndCheckAccess(expenseId);

		// 2. Validate request
		if (request == null || request.getParticipants() == null || request.getParticipants().isEmpty()) {

			throw new IllegalArgumentException("At least one participant is required");
		}

		// 3. Prevent splitting the same expense twice
		if (expenseSplitRepository.existsByExpenseId(expenseId)) {
			throw new IllegalArgumentException("This expense has already been split");
		}

		// 4. Get expense amount
		BigDecimal expenseAmount = expense.getAmount();

		if (expenseAmount == null || expenseAmount.compareTo(BigDecimal.ZERO) <= 0) {

			throw new IllegalArgumentException("Expense amount must be greater than zero");
		}

		// 5. Prepare collections
		List<CustomSplitParticipantRequest> participants = request.getParticipants();

		Set<Long> participantIds = new HashSet<>();
		List<Long> userIds = new ArrayList<>();

		BigDecimal totalCustomAmount = BigDecimal.ZERO;

		// 6. Validate participant IDs and share amounts
		for (CustomSplitParticipantRequest participant : participants) {

			if (participant == null || participant.getUserId() == null) {
				throw new IllegalArgumentException("Participant user ID is required");
			}

			if (!participantIds.add(participant.getUserId())) {
				throw new IllegalArgumentException("Duplicate participant IDs are not allowed");
			}

			BigDecimal shareAmount = participant.getShareAmount();

			if (shareAmount == null || shareAmount.compareTo(BigDecimal.ZERO) <= 0) {

				throw new IllegalArgumentException("Every share amount must be greater than zero");
			}

			if (shareAmount.scale() > 2) {
				throw new IllegalArgumentException("Share amount must have at most 2 decimal places");
			}

			userIds.add(participant.getUserId());

			totalCustomAmount = totalCustomAmount.add(shareAmount);
		}

		// 7. Check total shares
		if (totalCustomAmount.compareTo(expenseAmount) != 0) {

			throw new IllegalArgumentException("Total custom shares must equal the expense amount. "
					+ "Expense amount: " + expenseAmount + ", Custom shares total: " + totalCustomAmount);
		}

		// 8. Retrieve participants from database
		List<User> users = userRepository.findAllById(userIds);

		if (users.size() != userIds.size()) {
			throw new ResourceNotFoundException("One or more participants were not found");
		}

		// 9. Create user map and validate event membership
		Map<Long, User> userMap = new HashMap<>();

		for (User user : users) {

			userMap.put(user.getId(), user);

			boolean isMember = expense.getEvent().getMembers().stream()
					.anyMatch(member -> member.getId().equals(user.getId()));

			if (!isMember) {
				throw new IllegalArgumentException("User ID " + user.getId() + " is not a member of this event");
			}
		}

		// 10. Create split records and response objects
		List<ExpenseSplit> splits = new ArrayList<>();
		List<CustomSplitResponse> responses = new ArrayList<>();

		for (CustomSplitParticipantRequest participant : participants) {

			User user = userMap.get(participant.getUserId());

			ExpenseSplit expenseSplit = new ExpenseSplit();

			expenseSplit.setExpense(expense);
			expenseSplit.setUser(user);
			expenseSplit.setShareAmount(participant.getShareAmount());

			splits.add(expenseSplit);

			CustomSplitResponse response = new CustomSplitResponse();

			response.setUserId(user.getId());
			response.setUserName(user.getFullName());
			response.setShareAmount(participant.getShareAmount());

			responses.add(response);
		}

		// 11. Save all split records
		expenseSplitRepository.saveAll(splits);

		// 12. Return response
		return responses;
	}

	// =====================================================
	// RETRIEVE EXPENSE SPLIT DETAILS
	// =====================================================

	@Override
	@Transactional(readOnly = true)
	public List<ExpenseSplitResponse> getExpenseSplits(Long expenseId) {

		// 1. Find expense and verify event membership
		findExpenseAndCheckAccess(expenseId);

		// 2. Retrieve split records
		List<ExpenseSplit> expenseSplits = expenseSplitRepository.findByExpenseId(expenseId);

		// 3. Prepare response list
		List<ExpenseSplitResponse> responses = new ArrayList<>();

		// 4. Convert entities into DTOs
		for (ExpenseSplit split : expenseSplits) {

			ExpenseSplitResponse response = new ExpenseSplitResponse();

			response.setSplitId(split.getId());
			response.setUserId(split.getUser().getId());
			response.setUserName(split.getUser().getFullName());
			response.setShareAmount(split.getShareAmount());

			responses.add(response);
		}

		// 5. Return response
		return responses;
	}

	// =====================================================
	// UPDATE EXPENSE SPLITS
	// =====================================================

	@Override
	@Transactional
	public List<ExpenseSplitResponse> updateExpenseSplits(Long expenseId, UpdateExpenseSplitRequest request) {

		// 1. Find expense and verify event membership
		Expense expense = findExpenseAndCheckAccess(expenseId);

		// 2. Retrieve existing split records
		List<ExpenseSplit> existingSplits = expenseSplitRepository.findByExpenseId(expenseId);

		if (existingSplits.isEmpty()) {
			throw new IllegalArgumentException("This expense has not been split yet");
		}

		// 3. Validate request
		if (request == null || request.getParticipants() == null || request.getParticipants().isEmpty()) {

			throw new IllegalArgumentException("At least one participant is required");
		}

		// 4. Prepare collections
		Set<Long> userIds = new HashSet<>();
		BigDecimal totalShare = BigDecimal.ZERO;

		// 5. Validate participants and calculate total
		for (CustomSplitParticipantRequest participant : request.getParticipants()) {

			if (participant == null || participant.getUserId() == null) {
				throw new IllegalArgumentException("Participant user ID is required");
			}

			if (!userIds.add(participant.getUserId())) {
				throw new IllegalArgumentException("Duplicate participant IDs are not allowed");
			}

			BigDecimal shareAmount = participant.getShareAmount();

			if (shareAmount == null || shareAmount.compareTo(BigDecimal.ZERO) <= 0) {

				throw new IllegalArgumentException("Share amount must be greater than zero");
			}

			if (shareAmount.scale() > 2) {
				throw new IllegalArgumentException("Share amount must have at most 2 decimal places");
			}

			totalShare = totalShare.add(shareAmount);
		}

		// 6. Validate total against original expense amount
		if (totalShare.compareTo(expense.getAmount()) != 0) {

			throw new IllegalArgumentException("Total split amount must equal expense amount: " + expense.getAmount());
		}

		// 7. Map existing records by user ID
		Map<Long, ExpenseSplit> existingSplitMap = new HashMap<>();

		for (ExpenseSplit split : existingSplits) {
			existingSplitMap.put(split.getUser().getId(), split);
		}

		// 8. Retrieve users and validate event membership
		List<Long> participantIds = new ArrayList<>(userIds);

		List<User> users = userRepository.findAllById(participantIds);

		if (users.size() != participantIds.size()) {
			throw new ResourceNotFoundException("One or more participants were not found");
		}

		Map<Long, User> userMap = new HashMap<>();

		for (User user : users) {

			userMap.put(user.getId(), user);

			boolean isMember = expense.getEvent().getMembers().stream()
					.anyMatch(member -> member.getId().equals(user.getId()));

			if (!isMember) {
				throw new IllegalArgumentException("User ID " + user.getId() + " is not a member of this event");
			}
		}

		// 9. Update existing records or create new records
		List<ExpenseSplit> updatedSplits = new ArrayList<>();

		for (CustomSplitParticipantRequest participant : request.getParticipants()) {

			Long userId = participant.getUserId();

			User user = userMap.get(userId);

			ExpenseSplit split = existingSplitMap.get(userId);

			if (split == null) {

				split = new ExpenseSplit();

				split.setExpense(expense);
				split.setUser(user);
			}

			split.setShareAmount(participant.getShareAmount());

			updatedSplits.add(split);
		}

		// 10. Remove participants not included in the new request
		List<ExpenseSplit> splitsToDelete = new ArrayList<>();

		for (ExpenseSplit split : existingSplits) {

			if (!userIds.contains(split.getUser().getId())) {
				splitsToDelete.add(split);
			}
		}

		expenseSplitRepository.deleteAll(splitsToDelete);

		// 11. Save updated records
		List<ExpenseSplit> savedSplits = expenseSplitRepository.saveAll(updatedSplits);

		// 12. Convert updated records into response DTOs
		List<ExpenseSplitResponse> responses = new ArrayList<>();

		for (ExpenseSplit split : savedSplits) {

			ExpenseSplitResponse response = new ExpenseSplitResponse();

			response.setSplitId(split.getId());
			response.setUserId(split.getUser().getId());
			response.setUserName(split.getUser().getFullName());
			response.setShareAmount(split.getShareAmount());

			responses.add(response);
		}

		// 13. Return updated split details
		return responses;
	}

	// =====================================================
	// DELETE EXPENSE SPLITS
	// =====================================================

	@Override
	@Transactional
	public void deleteExpenseSplits(Long expenseId) {

		// 1. Find expense and verify event membership
		findExpenseAndCheckAccess(expenseId);

		// 2. Check whether split records exist
		boolean splitsExist = expenseSplitRepository.existsByExpenseId(expenseId);

		if (!splitsExist) {
			throw new IllegalArgumentException("No split records found for expense ID: " + expenseId);
		}

		// 3. Delete all splits associated with this expense
		expenseSplitRepository.deleteByExpenseId(expenseId);
	}

	// =====================================================
	// USER-WISE EXPENSE SPLIT MANAGEMENT
	// =====================================================

	@Override
	@Transactional(readOnly = true)
	public List<UserExpenseSplitResponse> getUserExpenseSplits(Long userId) {

		// Verify that the requested user is the currently logged-in user
		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		if (!currentUserId.equals(userId)) {
			throw new AccessDeniedException("You are not authorized to access this user's expense splits");
		}

		// 1. Check whether user exists
		userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		// 2. Retrieve all splits belonging to this user
		List<ExpenseSplit> splits = expenseSplitRepository.findByUserId(userId);

		// 3. Prepare response list
		List<UserExpenseSplitResponse> responses = new ArrayList<>();

		// 4. Convert entity records into response DTOs
		for (ExpenseSplit split : splits) {

			Expense expense = split.getExpense();

			// Only include splits from events the user currently belongs to
			eventAuthorizationService.checkEventMembership(expense.getEvent().getId());

			UserExpenseSplitResponse response = new UserExpenseSplitResponse();

			response.setSplitId(split.getId());
			response.setExpenseId(expense.getId());
			response.setExpenseDescription(expense.getDescription());
			response.setExpenseAmount(expense.getAmount());
			response.setShareAmount(split.getShareAmount());
			response.setCategory(expense.getCategory().name());
			response.setExpenseDate(expense.getExpenseDate());
			response.setEventId(expense.getEvent().getId());
			response.setEventName(expense.getEvent().getEventName());

			responses.add(response);
		}

		// 5. Return response
		return responses;
	}
}