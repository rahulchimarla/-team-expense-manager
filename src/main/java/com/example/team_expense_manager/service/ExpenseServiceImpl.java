package com.example.team_expense_manager.service;

import java.util.List;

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

	public ExpenseServiceImpl(ExpenseRepository expenseRepository, EventRepository eventRepository,
			UserRepository userRepository, ExpenseSplitRepository expenseSplitRepository) {

		this.expenseRepository = expenseRepository;
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.expenseSplitRepository = expenseSplitRepository;
	}

	// Create a new expense
	@Override
	@Transactional
	public ExpenseResponseDTO createExpense(ExpenseRequestDTO expenseRequestDTO) {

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

		return convertToResponseDTO(expense);
	}

	// Get all expenses
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getAllExpenses() {

		return expenseRepository.findAll().stream().map(this::convertToResponseDTO).toList();
	}

	// Get expenses by event
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getExpensesByEvent(Long eventId) {

		if (!eventRepository.existsById(eventId)) {
			throw new ResourceNotFoundException("Event not found with ID: " + eventId);
		}

		return expenseRepository.findByEventId(eventId).stream().map(this::convertToResponseDTO).toList();
	}

	// Get expenses by user
	@Override
	@Transactional(readOnly = true)
	public List<ExpenseResponseDTO> getExpensesByUser(Long userId) {

		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException("User not found with ID: " + userId);
		}

		return expenseRepository.findByPaidById(userId).stream().map(this::convertToResponseDTO).toList();
	}

	// Update an existing expense
	@Override
	@Transactional
	public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO expenseRequestDTO) {

		// Step 1: Find existing expense
		Expense expense = findExpense(id);

		// Step 2: Check whether the expense has already been split
		if (expenseSplitRepository.existsByExpenseId(id)) {

			throw new IllegalArgumentException("Cannot update this expense because it has already been split. "
					+ "Remove or recalculate its splits first.");
		}

		// Step 3: Find updated event and payer
		Event event = findEvent(expenseRequestDTO.getEventId());

		User user = findUser(expenseRequestDTO.getPaidById());

		// Step 4: Validate payer membership
		validateEventMember(event, user);

		// Step 5: Update expense fields
		expense.setDescription(expenseRequestDTO.getDescription());
		expense.setAmount(expenseRequestDTO.getAmount());
		expense.setCategory(expenseRequestDTO.getCategory());
		expense.setExpenseDate(expenseRequestDTO.getExpenseDate());
		expense.setEvent(event);
		expense.setPaidBy(user);

		// Step 6: Save updated expense
		Expense updatedExpense = expenseRepository.save(expense);

		return convertToResponseDTO(updatedExpense);
	}

	// Delete an expense
	@Override
	@Transactional
	public void deleteExpense(Long id) {

		// Step 1: Find existing expense
		Expense expense = findExpense(id);

		// Step 2: Delete associated split records first
		expenseSplitRepository.deleteByExpenseId(id);

		// Step 3: Delete the expense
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

	// Validate event membership
	private void validateEventMember(Event event, User user) {

		if (event.getMembers() == null || !event.getMembers().contains(user)) {

			throw new IllegalArgumentException("Expense payer must be a member of this event");
		}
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