package com.example.team_expense_manager.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.SettlementRequestDTO;
import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.SettlementAnalyticsResponse;
import com.example.team_expense_manager.dto.response.SettlementResponseDTO;
import com.example.team_expense_manager.dto.response.SettlementSummaryResponse;
import com.example.team_expense_manager.dto.response.UserBalanceResponse;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.Settlement;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.enums.SettlementStatus;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.SettlementRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
@Transactional
public class SettlementManagementServiceImpl implements SettlementManagementService {

	private final SettlementRepository settlementRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final BalanceService balanceService;
	private final EventAuthorizationService eventAuthorizationService;

	// Constructor injection
	public SettlementManagementServiceImpl(SettlementRepository settlementRepository, EventRepository eventRepository,
			UserRepository userRepository, BalanceService balanceService,
			EventAuthorizationService eventAuthorizationService) {

		this.settlementRepository = settlementRepository;
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.balanceService = balanceService;
		this.eventAuthorizationService = eventAuthorizationService;
	}

	// 1. Create a new settlement
	@Override
	public SettlementResponseDTO createSettlement(Long eventId, SettlementRequestDTO request) {

		// Verify that the logged-in user belongs to this event
		eventAuthorizationService.checkEventMembership(eventId);

		// Find event
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Find payer
		User fromUser = userRepository.findById(request.getFromUserId()).orElseThrow(
				() -> new ResourceNotFoundException("Payer not found with ID: " + request.getFromUserId()));

		// Find receiver
		User toUser = userRepository.findById(request.getToUserId()).orElseThrow(
				() -> new ResourceNotFoundException("Receiver not found with ID: " + request.getToUserId()));

		// Prevent self-settlement
		if (fromUser.getId().equals(toUser.getId())) {
			throw new IllegalArgumentException("Payer and receiver cannot be the same user");
		}

		// Validate payer membership
		if (!event.getMembers().contains(fromUser)) {
			throw new IllegalArgumentException("Payer is not a member of event ID: " + eventId);
		}

		// Validate receiver membership
		if (!event.getMembers().contains(toUser)) {
			throw new IllegalArgumentException("Receiver is not a member of event ID: " + eventId);
		}

		// Validate payer, receiver and settlement amount
		validatePayerAndReceiver(eventId, fromUser.getId(), toUser.getId(), request.getAmount());

		// Create settlement entity
		Settlement settlement = new Settlement();

		settlement.setEvent(event);
		settlement.setFromUser(fromUser);
		settlement.setToUser(toUser);
		settlement.setAmount(request.getAmount());
		settlement.setStatus(SettlementStatus.PENDING);

		// Save settlement
		Settlement savedSettlement = settlementRepository.save(settlement);

		return convertToResponseDTO(savedSettlement);
	}

	// 2. Validate payer, receiver and settlement amount
	private void validatePayerAndReceiver(Long eventId, Long fromUserId, Long toUserId, BigDecimal settlementAmount) {

		// Retrieve current event balances
		EventBalanceResponse eventBalances = balanceService.getEventBalances(eventId);

		UserBalanceResponse payerBalance = null;
		UserBalanceResponse receiverBalance = null;

		// Find payer and receiver balances
		for (UserBalanceResponse balance : eventBalances.getMemberBalances()) {

			if (balance.getUserId().equals(fromUserId)) {
				payerBalance = balance;
			}

			if (balance.getUserId().equals(toUserId)) {
				receiverBalance = balance;
			}
		}

		// Verify payer membership
		if (payerBalance == null) {
			throw new IllegalArgumentException("Payer is not a member of this event");
		}

		// Verify receiver membership
		if (receiverBalance == null) {
			throw new IllegalArgumentException("Receiver is not a member of this event");
		}

		// Payer must have an outstanding debt
		if (payerBalance.getNetBalance().compareTo(BigDecimal.ZERO) >= 0) {
			throw new IllegalArgumentException("Payer does not have any outstanding debt");
		}

		// Receiver must have an outstanding receivable
		if (receiverBalance.getNetBalance().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Receiver does not have any outstanding receivable");
		}

		// Retrieve existing pending settlements
		List<Settlement> pendingSettlements = settlementRepository.findByEventIdAndStatus(eventId,
				SettlementStatus.PENDING);

		BigDecimal pendingPayerAmount = BigDecimal.ZERO;
		BigDecimal pendingReceiverAmount = BigDecimal.ZERO;

		// Calculate existing pending settlement amounts
		for (Settlement settlement : pendingSettlements) {

			// Pending payments made by this payer
			if (settlement.getFromUser().getId().equals(fromUserId)) {
				pendingPayerAmount = pendingPayerAmount.add(settlement.getAmount());
			}

			// Pending payments intended for this receiver
			if (settlement.getToUser().getId().equals(toUserId)) {
				pendingReceiverAmount = pendingReceiverAmount.add(settlement.getAmount());
			}
		}

		// Calculate available outstanding debt
		BigDecimal availableDebt = payerBalance.getNetBalance().abs().subtract(pendingPayerAmount);

		// Calculate available receivable
		BigDecimal availableReceivable = receiverBalance.getNetBalance().subtract(pendingReceiverAmount);

		// Validate settlement amount against payer's debt
		if (settlementAmount.compareTo(availableDebt) > 0) {
			throw new IllegalArgumentException("Settlement amount exceeds payer's available outstanding debt. "
					+ "Available amount: " + availableDebt);
		}

		// Validate settlement amount against receiver's receivable
		if (settlementAmount.compareTo(availableReceivable) > 0) {
			throw new IllegalArgumentException("Settlement amount exceeds receiver's available receivable. "
					+ "Available amount: " + availableReceivable);
		}
	}

	// 3. Get settlements for an event with optional status filtering
	@Override
	@Transactional(readOnly = true)
	public List<SettlementResponseDTO> getEventSettlements(Long eventId, SettlementStatus status) {

		// Verify event membership
		eventAuthorizationService.checkEventMembership(eventId);

		// Validate event
		eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		List<Settlement> settlements;

		// If status is not provided, retrieve all settlements
		if (status == null) {
			settlements = settlementRepository.findByEventIdOrderByCreatedAtDesc(eventId);
		} else {
			// Retrieve settlements matching the requested status
			settlements = settlementRepository.findByEventIdAndStatusOrderByCreatedAtDesc(eventId, status);
		}

		// Convert entities into response DTOs
		return settlements.stream().map(this::convertToResponseDTO).collect(Collectors.toList());
	}

	// 4. Get settlement by ID
	@Override
	@Transactional(readOnly = true)
	public SettlementResponseDTO getSettlementById(Long settlementId) {

		Settlement settlement = findSettlementAndCheckAccess(settlementId);

		return convertToResponseDTO(settlement);
	}

	// 5. Mark settlement as completed
	@Override
	public SettlementResponseDTO completeSettlement(Long settlementId) {

		Settlement settlement = findSettlementAndCheckAccess(settlementId);

		// Prevent duplicate completion
		if (settlement.getStatus() == SettlementStatus.COMPLETED) {
			throw new IllegalArgumentException("Settlement is already completed");
		}

		settlement.setStatus(SettlementStatus.COMPLETED);
		settlement.setCompletedAt(LocalDateTime.now());

		Settlement updatedSettlement = settlementRepository.save(settlement);

		return convertToResponseDTO(updatedSettlement);
	}

	// 6. Delete settlement
	@Override
	public void deleteSettlement(Long settlementId) {

		Settlement settlement = findSettlementAndCheckAccess(settlementId);

		// Prevent deletion of completed settlements
		if (settlement.getStatus() == SettlementStatus.COMPLETED) {
			throw new IllegalArgumentException("Completed settlements cannot be deleted");
		}

		// Delete pending settlement
		settlementRepository.delete(settlement);
	}

	// 7. Find settlement and verify event membership
	private Settlement findSettlementAndCheckAccess(Long settlementId) {

		Settlement settlement = settlementRepository.findById(settlementId)
				.orElseThrow(() -> new ResourceNotFoundException("Settlement not found with ID: " + settlementId));

		// Verify membership in the settlement's event
		Long eventId = settlement.getEvent().getId();

		eventAuthorizationService.checkEventMembership(eventId);

		return settlement;
	}

	// 8. Convert Settlement entity into Response DTO
	private SettlementResponseDTO convertToResponseDTO(Settlement settlement) {

		SettlementResponseDTO response = new SettlementResponseDTO();

		response.setId(settlement.getId());

		response.setEventId(settlement.getEvent().getId());
		response.setEventName(settlement.getEvent().getEventName());

		response.setFromUserId(settlement.getFromUser().getId());
		response.setFromUserName(settlement.getFromUser().getFullName());

		response.setToUserId(settlement.getToUser().getId());
		response.setToUserName(settlement.getToUser().getFullName());

		response.setAmount(settlement.getAmount());
		response.setStatus(settlement.getStatus());

		response.setCreatedAt(settlement.getCreatedAt());
		response.setCompletedAt(settlement.getCompletedAt());

		return response;
	}

	// 9. Get settlement summary for an event
	@Override
	@Transactional(readOnly = true)
	public SettlementSummaryResponse getSettlementSummary(Long eventId) {

		// Verify event membership
		eventAuthorizationService.checkEventMembership(eventId);

		// Verify that the event exists
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Retrieve all settlements for this event
		List<Settlement> settlements = settlementRepository.findByEventId(eventId);

		// Initialize counters
		long totalSettlementCount = 0;
		long pendingSettlementCount = 0;
		long completedSettlementCount = 0;

		// Initialize amount totals
		BigDecimal totalSettlementAmount = BigDecimal.ZERO;
		BigDecimal pendingSettlementAmount = BigDecimal.ZERO;
		BigDecimal completedSettlementAmount = BigDecimal.ZERO;

		// Calculate counts and amounts
		for (Settlement settlement : settlements) {

			totalSettlementCount++;

			totalSettlementAmount = totalSettlementAmount.add(settlement.getAmount());

			if (settlement.getStatus() == SettlementStatus.PENDING) {

				pendingSettlementCount++;

				pendingSettlementAmount = pendingSettlementAmount.add(settlement.getAmount());

			} else if (settlement.getStatus() == SettlementStatus.COMPLETED) {

				completedSettlementCount++;

				completedSettlementAmount = completedSettlementAmount.add(settlement.getAmount());
			}
		}

		// Create summary response
		SettlementSummaryResponse response = new SettlementSummaryResponse();

		response.setEventId(event.getId());
		response.setEventName(event.getEventName());

		response.setTotalSettlementCount(totalSettlementCount);
		response.setPendingSettlementCount(pendingSettlementCount);
		response.setCompletedSettlementCount(completedSettlementCount);

		response.setTotalSettlementAmount(totalSettlementAmount);
		response.setPendingSettlementAmount(pendingSettlementAmount);
		response.setCompletedSettlementAmount(completedSettlementAmount);

		return response;
	}

	// 10. Get settlement analytics for an event
	@Override
	@Transactional(readOnly = true)
	public SettlementAnalyticsResponse getSettlementAnalytics(Long eventId) {

		// Verify event membership
		eventAuthorizationService.checkEventMembership(eventId);

		// Validate event
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Retrieve all settlements for this event
		List<Settlement> settlements = settlementRepository.findByEventId(eventId);

		// Initialize counters
		long totalSettlementCount = settlements.size();
		long pendingSettlementCount = 0;
		long completedSettlementCount = 0;

		// Initialize amount variables
		BigDecimal totalSettlementAmount = BigDecimal.ZERO;
		BigDecimal pendingSettlementAmount = BigDecimal.ZERO;
		BigDecimal completedSettlementAmount = BigDecimal.ZERO;

		BigDecimal largestSettlementAmount = BigDecimal.ZERO;
		BigDecimal smallestSettlementAmount = null;

		// Calculate counts and amounts
		for (Settlement settlement : settlements) {

			BigDecimal amount = settlement.getAmount();

			totalSettlementAmount = totalSettlementAmount.add(amount);

			// Find largest settlement
			if (amount.compareTo(largestSettlementAmount) > 0) {
				largestSettlementAmount = amount;
			}

			// Find smallest settlement
			if (smallestSettlementAmount == null || amount.compareTo(smallestSettlementAmount) < 0) {

				smallestSettlementAmount = amount;
			}

			// Calculate pending and completed amounts
			if (settlement.getStatus() == SettlementStatus.PENDING) {

				pendingSettlementCount++;

				pendingSettlementAmount = pendingSettlementAmount.add(amount);

			} else if (settlement.getStatus() == SettlementStatus.COMPLETED) {

				completedSettlementCount++;

				completedSettlementAmount = completedSettlementAmount.add(amount);
			}
		}

		// Handle event with zero settlements
		if (smallestSettlementAmount == null) {
			smallestSettlementAmount = BigDecimal.ZERO;
		}

		// Calculate average settlement amount
		BigDecimal averageSettlementAmount = BigDecimal.ZERO;

		if (totalSettlementCount > 0) {
			averageSettlementAmount = totalSettlementAmount.divide(BigDecimal.valueOf(totalSettlementCount), 2,
					RoundingMode.HALF_UP);
		}

		// Calculate completion percentage
		BigDecimal completionPercentage = BigDecimal.ZERO;

		if (totalSettlementCount > 0) {
			completionPercentage = BigDecimal.valueOf(completedSettlementCount).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalSettlementCount), 2, RoundingMode.HALF_UP);
		}

		// Calculate pending percentage
		BigDecimal pendingPercentage = BigDecimal.ZERO;

		if (totalSettlementCount > 0) {
			pendingPercentage = BigDecimal.valueOf(pendingSettlementCount).multiply(BigDecimal.valueOf(100))
					.divide(BigDecimal.valueOf(totalSettlementCount), 2, RoundingMode.HALF_UP);
		}

		// Create analytics response
		SettlementAnalyticsResponse response = new SettlementAnalyticsResponse();

		response.setEventId(event.getId());
		response.setEventName(event.getEventName());

		response.setTotalSettlementCount(totalSettlementCount);
		response.setPendingSettlementCount(pendingSettlementCount);
		response.setCompletedSettlementCount(completedSettlementCount);

		response.setTotalSettlementAmount(totalSettlementAmount);
		response.setPendingSettlementAmount(pendingSettlementAmount);
		response.setCompletedSettlementAmount(completedSettlementAmount);

		response.setAverageSettlementAmount(averageSettlementAmount);
		response.setLargestSettlementAmount(largestSettlementAmount);
		response.setSmallestSettlementAmount(smallestSettlementAmount);

		response.setCompletionPercentage(completionPercentage);
		response.setPendingPercentage(pendingPercentage);

		return response;
	}
}