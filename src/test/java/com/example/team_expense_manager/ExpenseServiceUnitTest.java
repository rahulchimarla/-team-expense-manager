package com.example.team_expense_manager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import com.example.team_expense_manager.service.EventAuthorizationService;
import com.example.team_expense_manager.service.ExpenseServiceImpl;
import com.example.team_expense_manager.service.ExpenseSplitService;
import com.example.team_expense_manager.dto.request.EqualSplitRequest;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceUnitTest {

	@Mock
	private ExpenseRepository expenseRepository;

	@Mock
	private EventRepository eventRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private ExpenseSplitRepository expenseSplitRepository;

	@Mock
	private EventAuthorizationService eventAuthorizationService;

	@Mock
	private ExpenseSplitService expenseSplitService;

	@InjectMocks
	private ExpenseServiceImpl expenseService;

	private Event event;
	private User user;
	private Expense expense;
	private ExpenseRequestDTO requestDTO;

	@BeforeEach
	void setUp() {

		event = new Event();
		event.setId(1L);
		event.setEventName("Goa Trip");

		user = new User();
		user.setId(1L);
		user.setFullName("Rahul");

		event.setMembers(new HashSet<>(Set.of(user)));

		expense = new Expense();
		expense.setId(1L);
		expense.setDescription("Hotel Booking");
		expense.setAmount(new BigDecimal("5000.00"));
		expense.setCategory(com.example.team_expense_manager.enums.ExpenseCategory.values()[0]);
		expense.setExpenseDate(LocalDate.now());
		expense.setEvent(event);
		expense.setPaidBy(user);

		requestDTO = new ExpenseRequestDTO();
		requestDTO.setDescription("Hotel Booking");
		requestDTO.setAmount(new BigDecimal("5000.00"));
		requestDTO.setCategory(expense.getCategory());
		requestDTO.setExpenseDate(LocalDate.now());
		requestDTO.setEventId(1L);
		requestDTO.setPaidById(1L);
	}

	// CREATE EXPENSE TESTS

	@Test
	void testCreateExpenseSuccessfully() {

		when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
			Expense saved = invocation.getArgument(0);
			saved.setId(1L);
			return saved;
		});

		ExpenseResponseDTO response = expenseService.createExpense(requestDTO);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Hotel Booking", response.getDescription());
		assertEquals(new BigDecimal("5000.00"), response.getAmount());
		assertEquals("Goa Trip", response.getEventName());
		assertEquals("Rahul", response.getPaidByName());

		verify(eventAuthorizationService).checkEventMembership(1L);
		verify(expenseRepository).save(any(Expense.class));
		verify(expenseSplitService).splitExpenseEqually(eq(1L), any(EqualSplitRequest.class));
	}

	@Test
	void testCreateExpenseWhenEventNotFound() {

		when(eventRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.createExpense(requestDTO));

		verify(expenseRepository, never()).save(any());
	}

	@Test
	void testCreateExpenseWhenUserNotFound() {

		when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.createExpense(requestDTO));

		verify(expenseRepository, never()).save(any());
	}

	@Test
	void testCreateExpenseWhenPayerIsNotEventMember() {

		Event emptyEvent = new Event();
		emptyEvent.setId(1L);
		emptyEvent.setEventName("Goa Trip");
		emptyEvent.setMembers(new HashSet<>());

		when(eventRepository.findById(1L)).thenReturn(Optional.of(emptyEvent));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThrows(IllegalArgumentException.class, () -> expenseService.createExpense(requestDTO));

		verify(expenseRepository, never()).save(any());
	}

	

	// GET EXPENSE BY ID TESTS

	@Test
	void testGetExpenseByIdSuccessfully() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

		ExpenseResponseDTO response = expenseService.getExpenseById(1L);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Hotel Booking", response.getDescription());

		verify(eventAuthorizationService).checkEventMembership(1L);
	}

	@Test
	void testGetExpenseByIdWhenNotFound() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.getExpenseById(1L));

		verify(eventAuthorizationService, never()).checkEventMembership(anyLong());
	}

	// GET ALL EXPENSES TESTS

	@Test
	void testGetAllExpensesSuccessfully() {

		User currentUser = new User();
		currentUser.setId(1L);
		currentUser.setEvents(new HashSet<>(Set.of(event)));

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
		when(expenseRepository.findAll()).thenReturn(List.of(expense));

		List<ExpenseResponseDTO> response = expenseService.getAllExpenses();

		assertEquals(1, response.size());
		assertEquals("Hotel Booking", response.get(0).getDescription());
	}

	@Test
	void testGetAllExpensesWhenUserHasNoEvents() {

		User currentUser = new User();
		currentUser.setId(1L);
		currentUser.setEvents(new HashSet<>());

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
		when(expenseRepository.findAll()).thenReturn(List.of(expense));

		List<ExpenseResponseDTO> response = expenseService.getAllExpenses();

		assertTrue(response.isEmpty());
	}

	@Test
	void testGetAllExpensesWhenCurrentUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.getAllExpenses());
	}

	// GET EXPENSES BY EVENT TESTS

	@Test
	void testGetExpensesByEventSuccessfully() {

		when(expenseRepository.findByEventId(1L)).thenReturn(List.of(expense));

		List<ExpenseResponseDTO> response = expenseService.getExpensesByEvent(1L);

		assertEquals(1, response.size());
		assertEquals("Hotel Booking", response.get(0).getDescription());

		verify(eventAuthorizationService).checkEventMembership(1L);
	}

	@Test
	void testGetExpensesByEventWhenNoExpensesExist() {

		when(expenseRepository.findByEventId(1L)).thenReturn(List.of());

		List<ExpenseResponseDTO> response = expenseService.getExpensesByEvent(1L);

		assertTrue(response.isEmpty());
	}

	// GET EXPENSES BY USER TESTS

	@Test
	void testGetExpensesByUserSuccessfully() {

		User currentUser = new User();
		currentUser.setId(1L);
		currentUser.setEvents(new HashSet<>(Set.of(event)));

		when(userRepository.existsById(1L)).thenReturn(true);
		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
		when(expenseRepository.findByPaidById(1L)).thenReturn(List.of(expense));

		List<ExpenseResponseDTO> response = expenseService.getExpensesByUser(1L);

		assertEquals(1, response.size());
		assertEquals("Rahul", response.get(0).getPaidByName());
	}

	@Test
	void testGetExpensesByUserWhenUserNotFound() {

		when(userRepository.existsById(1L)).thenReturn(false);

		assertThrows(ResourceNotFoundException.class, () -> expenseService.getExpensesByUser(1L));
	}

	@Test
	void testGetExpensesByUserFiltersOtherEvents() {

		User currentUser = new User();
		currentUser.setId(1L);
		currentUser.setEvents(new HashSet<>());

		when(userRepository.existsById(1L)).thenReturn(true);
		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(currentUser));
		when(expenseRepository.findByPaidById(1L)).thenReturn(List.of(expense));

		List<ExpenseResponseDTO> response = expenseService.getExpensesByUser(1L);

		assertTrue(response.isEmpty());
	}

	// UPDATE EXPENSE TESTS

	@Test
	void testUpdateExpenseSuccessfully() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
		when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(expenseRepository.save(any(Expense.class))).thenReturn(expense);

		requestDTO.setDescription("Updated Hotel Booking");
		requestDTO.setAmount(new BigDecimal("6000.00"));

		ExpenseResponseDTO response = expenseService.updateExpense(1L, requestDTO);

		assertEquals("Updated Hotel Booking", response.getDescription());
		assertEquals(new BigDecimal("6000.00"), response.getAmount());

		verify(expenseSplitRepository).deleteByExpenseId(1L);
		verify(expenseSplitService).splitExpenseEqually(eq(1L), any(EqualSplitRequest.class));
	}

	@Test
	void testUpdateExpenseWhenExpenseNotFound() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.updateExpense(1L, requestDTO));
	}

	@Test
	void testUpdateExpenseWhenNewEventNotFound() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
		when(eventRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.updateExpense(1L, requestDTO));
	}

	@Test
	void testUpdateExpenseWhenUserNotFound() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
		when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.updateExpense(1L, requestDTO));
	}

	@Test
	void testUpdateExpenseWhenPayerIsNotEventMember() {

		Event emptyEvent = new Event();
		emptyEvent.setId(1L);
		emptyEvent.setMembers(new HashSet<>());

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
		when(eventRepository.findById(1L)).thenReturn(Optional.of(emptyEvent));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThrows(IllegalArgumentException.class, () -> expenseService.updateExpense(1L, requestDTO));

		verify(expenseSplitRepository, never()).deleteByExpenseId(anyLong());
	}

	@Test
	void testUpdateExpenseWhenEventHasNoMembers() {

		event.setMembers(new HashSet<>());

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
		when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(expenseRepository.save(any(Expense.class))).thenReturn(expense);

		assertThrows(IllegalArgumentException.class, () -> expenseService.updateExpense(1L, requestDTO));

		verify(expenseSplitRepository).deleteByExpenseId(1L);
	}

	// DELETE EXPENSE TESTS

	@Test
	void testDeleteExpenseSuccessfully() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

		assertDoesNotThrow(() -> expenseService.deleteExpense(1L));

		verify(eventAuthorizationService).checkEventMembership(1L);
		verify(expenseSplitRepository).deleteByExpenseId(1L);
		verify(expenseRepository).delete(expense);
	}

	@Test
	void testDeleteExpenseWhenNotFound() {

		when(expenseRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> expenseService.deleteExpense(1L));

		verify(expenseRepository, never()).delete(any());
	}
}