
package com.example.team_expense_manager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.reset;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.EqualSplitRequest;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.Expense;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.enums.ExpenseCategory;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.ExpenseSplitRepository;
import com.example.team_expense_manager.repository.UserRepository;

@SpringBootTest
class ExpenseSplitServiceImplTest {

    @Autowired
    private ExpenseSplitService expenseSplitService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @MockitoSpyBean
    private ExpenseSplitRepository expenseSplitRepository;


    // Test 1: Verify Spring application context

    @Test
    void contextLoads() {

        // Application context should start successfully.

    }


    // Test 2: Verify transaction rollback

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldRollbackAllSplitsWhenDatabaseOperationFails() {

        Event event = null;

        Expense expense = null;

        List<User> users = List.of();

        try {

            // STEP 1: Create a dedicated test event

            event = new Event();

            event.setEventName(
                    "Rollback Test " + UUID.randomUUID()
            );

            event.setDescription(
                    "Transaction rollback testing"
            );

            event.setStartDate(LocalDate.now());

            event.setEndDate(
                    LocalDate.now().plusDays(2)
            );

            event = eventRepository.save(event);


            // STEP 2: Create three test users

            User user1 = createTestUser("Rahul");

            User user2 = createTestUser("Member2");

            User user3 = createTestUser("Member3");


            // Add users to the test event

            user1.getEvents().add(event);

            user2.getEvents().add(event);

            user3.getEvents().add(event);


            users = userRepository.saveAll(
                    List.of(user1, user2, user3)
            );


            // STEP 3: Create a ₹900 test expense

            expense = new Expense();

            expense.setDescription(
                    "Rollback Test Expense"
            );

            expense.setAmount(
                    new BigDecimal("900.00")
            );

            expense.setCategory(
                    ExpenseCategory.OTHER
            );

            expense.setExpenseDate(
                    LocalDate.now()
            );

            expense.setEvent(event);

            expense.setPaidBy(users.get(0));


            expense = expenseRepository.save(expense);


            // Store the expense ID in a final variable.
            // This allows us to use it safely inside a lambda.

            final Long testExpenseId = expense.getId();


            // STEP 4: Prepare equal split request

            EqualSplitRequest request = new EqualSplitRequest();

            request.setUserIds(
                    users.stream()
                            .map(User::getId)
                            .toList()
            );


            // STEP 5: Simulate a failure after saveAll executes

            doAnswer(invocation -> {

                // Execute the actual repository method

                invocation.callRealMethod();

                // Simulate a database operation failure

                throw new IllegalStateException(
                        "Simulated database operation failure"
                );

            }).when(expenseSplitRepository)
                    .saveAll(anyList());


            // STEP 6: Verify that the exception occurs

            assertThrows(
                    IllegalStateException.class,

                    () -> expenseSplitService.splitExpenseEqually(
                            testExpenseId,
                            request
                    )
            );


            // STEP 7: Verify transaction rollback

            assertEquals(
                    0,

                    expenseSplitRepository.findByExpenseId(
                            testExpenseId
                    ).size(),

                    "All split records should be rolled back"
            );

        } finally {

            // STEP 8: Reset Mockito spy

            reset(expenseSplitRepository);


            // STEP 9: Delete test expense and its splits

            if (expense != null) {

                expenseSplitRepository.deleteByExpenseId(
                        expense.getId()
                );

                expenseRepository.delete(expense);

            }


            // STEP 10: Remove test users

            if (!users.isEmpty()) {

                for (User user : users) {

                    user.getEvents().remove(event);

                }

                userRepository.saveAll(users);

                userRepository.deleteAll(users);

            }


            // STEP 11: Delete test event

            if (event != null) {

                eventRepository.delete(event);

            }

        }

    }


    // Helper method: Create a test user

    private User createTestUser(String name) {

        User user = new User();

        user.setFullName(name);

        user.setEmail(
                name.toLowerCase()
                        + "-"
                        + UUID.randomUUID()
                        + "@test.com"
        );

        user.setPasswordHash(
                "test-password-hash"
        );

        user.setPhoneNumber(null);

        return user;

    }

}