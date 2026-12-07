package com.example.team_expense_manager.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.ExpenseRequestDTO;
import com.example.team_expense_manager.dto.response.ExpenseResponseDTO;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.Expense;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.ExpenseSplitRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class ExpenseServiceImpl implements ExpenseService {

	private final ExpenseRepository expenseRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final ExpenseSplitRepository expenseSplitRepository;
	private final EventAuthorizationService eventAuthorizationService;

	public ExpenseServiceImpl(ExpenseRepository expenseRepository, EventRepository eventRepository,
			UserRepository userRepository, ExpenseSplitRepository expenseSplitRepository,
			EventAuthorizationService eventAuthorizationService) {

		this.expenseRepository = expenseRepository;
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.expenseSplitRepository = expenseSplitRepository;
		this.eventAuthorizationService = eventAuthorizationService;
	}

	// Create a new expense
	@Override
	@Transactional
	public ExpenseResponseDTO createExpense(ExpenseRequestDTO expenseRequestDTO) {

		// Check whether the logged-in user belongs to the event
		eventAuthorizationService.checkEventMembership(expenseRequestDTO.getEventId());

		Event event = findEvent(expenseRequestDTO.getEventId());

		User user = findUser(expenseRequestDTO.getPaidById());

		validateEventMember(event, user);

		Expense expense = new Expense();

		expense.setDescription(expenseRequestDTO.getDescription());
		expense.setAmount(expenseRequestDTO.getAmount());
		expense.setCategory(expenseRequestDTO.getCategory());
		expense.setExpenseDate(expenseRequestDTO.getExpenseDate());
		expense.setEvent(event);
		expense.setPaidBy(user);

		Expense savedExpense = expenseRepository.save(expense);

		return convertToResponseDTO(savedExpense);
	}

	// Get expense by ID
	@Override
	@Transactional(readOnly = true)
	public ExpenseResponseDTO getExpenseById(Long id) {

		Expense expense = findExpense(id);

		// Only event members can access this expense
		eventAuthorizationService.checkEventMembership(expense.getEvent().getId());

		return convertToResponseDTO(expense);
	}

	// Get all expenses belonging to the logged-in user's events
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getAllExpenses() {

		Set<Long> eventIds = getCurrentUserEventIds();

		return expenseRepository.findAll().stream().filter(expense -> eventIds.contains(expense.getEvent().getId()))
				.map(this::convertToResponseDTO).toList();
	}

	// Get expenses by event
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getExpensesByEvent(Long eventId) {

		eventAuthorizationService.checkEventMembership(eventId);

		return expenseRepository.findByEventId(eventId).stream().map(this::convertToResponseDTO).toList();
	}

	// Get expenses paid by a particular user
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getExpensesByUser(Long userId) {

		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User not found with ID: " + userId);
		}

		Set<Long> eventIds = getCurrentUserEventIds();

		return expenseRepository.findByPaidById(userId).stream()
				.filter(expense -> eventIds.contains(expense.getEvent().getId())).map(this::convertToResponseDTO)
				.toList();
	}

	// Update an existing expense
	@Override
	@Transactional
	public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO expenseRequestDTO) {

		// Find existing expense
		Expense expense = findExpense(id);

		// Verify access to the existing expense's event
		eventAuthorizationService.checkEventMembership(expense.getEvent().getId());

		// Check whether the expense has already been split
		if (expenseSplitRepository.existsByExpenseId(id)) {

			throw new IllegalArgumentException("Cannot update this expense because it has already been split. "
					+ "Remove or recalculate its splits first.");
		}

		// Find updated event and payer
		Event event = findEvent(expenseRequestDTO.getEventId());

		// Verify access to the destination event too
		eventAuthorizationService.checkEventMembership(expenseRequestDTO.getEventId());

		User user = findUser(expenseRequestDTO.getPaidById());

		validateEventMember(event, user);

		// Update expense fields
		expense.setDescription(expenseRequestDTO.getDescription());
		expense.setAmount(expenseRequestDTO.getAmount());
		expense.setCategory(expenseRequestDTO.getCategory());
		expense.setExpenseDate(expenseRequestDTO.getExpenseDate());
		expense.setEvent(event);
		expense.setPaidBy(user);

		Expense updatedExpense = expenseRepository.save(expense);

		return convertToResponseDTO(updatedExpense);
	}

	// Delete an expense
	@Override
	@Transactional
	public void deleteExpense(Long id) {

		Expense expense = findExpense(id);

		// Only members of this expense's event can delete it
		eventAuthorizationService.checkEventMembership(expense.getEvent().getId());

		// Delete associated split records first
		expenseSplitRepository.deleteByExpenseId(id);

		// Delete the expense
		expenseRepository.delete(expense);
	}

	// Find event by ID
	private Event findEvent(Long eventId) {

		return eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));
	}

	// Find user by ID
	private User findUser(Long userId) {

		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
	}

	// Find expense by ID
	private Expense findExpense(Long id) {

		return expenseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Expense not found with ID: " + id));
	}

	// Validate that the expense payer belongs to the event
	private void validateEventMember(Event event, User user) {

		if (event.getMembers() == null || !event.getMembers().contains(user)) {

			throw new IllegalArgumentException("Expense payer must be a member of this event");
		}
	}

	// Get event IDs belonging to the logged-in user
	private Set<Long> getCurrentUserEventIds() {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		User currentUser = findUser(currentUserId);

		return currentUser.getEvents().stream().map(Event::getId).collect(Collectors.toSet());
	}

	// Convert Expense entity into ExpenseResponseDTO
	private ExpenseResponseDTO convertToResponseDTO(Expense expense) {

		ExpenseResponseDTO responseDTO = new ExpenseResponseDTO();

		responseDTO.setId(expense.getId());
		responseDTO.setDescription(expense.getDescription());
		responseDTO.setAmount(expense.getAmount());
		responseDTO.setCategory(expense.getCategory());
		responseDTO.setExpenseDate(expense.getExpenseDate());

		responseDTO.setEventId(expense.getEvent().getId());
		responseDTO.setEventName(expense.getEvent().getEventName());

		responseDTO.setPaidById(expense.getPaidBy().getId());
		responseDTO.setPaidByName(expense.getPaidBy().getFullName());

		responseDTO.setCreatedAt(expense.getCreatedAt());

		return responseDTO;
	}
}