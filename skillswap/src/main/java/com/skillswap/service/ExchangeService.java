package com.skillswap.service;

import com.skillswap.dto.ExchangeProgressForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeRequest;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.NotificationType;
import com.skillswap.enums.RequestStatus;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ExchangeRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final ExchangeRequestRepository requestRepository;
    private final NotificationService notificationService;

    public ExchangeService(ExchangeRepository exchangeRepository,
                           ExchangeRequestRepository requestRepository,
                           NotificationService notificationService) {
        this.exchangeRepository = exchangeRepository;
        this.requestRepository = requestRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<Exchange> getExchangesForUser(Long userId, String tab) {
        if ("active".equalsIgnoreCase(tab)) {
            return exchangeRepository.findByParticipantIdAndStatuses(
                    userId, List.of(ExchangeStatus.ACCEPTED, ExchangeStatus.IN_PROGRESS)
            );
        }
        if ("awaiting".equalsIgnoreCase(tab)) {
            return exchangeRepository.findByParticipantId(userId).stream()
                    .filter(Exchange::isAwaitingConfirmation)
                    .toList();
        }
        if ("completed".equalsIgnoreCase(tab)) {
            return exchangeRepository.findByParticipantIdAndStatuses(
                    userId, List.of(ExchangeStatus.COMPLETED)
            );
        }
        return exchangeRepository.findByParticipantId(userId);
    }

    @Transactional(readOnly = true)
    public Exchange getAuthorizedExchange(Long exchangeId, Long currentUserId, boolean isAdmin) {
        Exchange exchange = exchangeRepository.findByIdWithParticipants(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange not found."));
        if (!isAdmin && !exchange.isParticipant(currentUserId)) {
            throw new UnauthorizedActionException("You are not a participant in this exchange.");
        }
        return exchange;
    }

    @Transactional
    public Exchange startExchange(Long exchangeId, Long currentUserId) {
        Exchange exchange = getAuthorizedExchange(exchangeId, currentUserId, false);
        if (exchange.getStatus() != ExchangeStatus.ACCEPTED) {
            throw new BusinessValidationException("Only accepted exchanges can be started.");
        }

        exchange.setStatus(ExchangeStatus.IN_PROGRESS);
        if (exchange.getStartedAt() == null) {
            exchange.setStartedAt(LocalDateTime.now());
        }
        if (exchange.getProgressPercent() == 0) {
            exchange.setProgressPercent(10);
        }
        Exchange saved = exchangeRepository.save(exchange);

        User other = exchange.getOtherParticipant(currentUserId);
        notificationService.notify(
                other,
                NotificationType.EXCHANGE_STARTED,
                "Skill Exchange Started",
                "Your exchange (" + exchange.getInitiatorTeachSkillName() + " ↔ " + exchange.getPartnerTeachSkillName() + ") is now In Progress.",
                "/exchanges/" + saved.getId()
        );
        return saved;
    }

    @Transactional
    public Exchange updateProgress(Long exchangeId, Long currentUserId, ExchangeProgressForm form) {
        Exchange exchange = getAuthorizedExchange(exchangeId, currentUserId, false);
        if (exchange.getStatus() == ExchangeStatus.COMPLETED || exchange.getStatus() == ExchangeStatus.CANCELLED) {
            throw new BusinessValidationException("Completed or cancelled exchanges cannot be updated.");
        }

        if (exchange.getStatus() == ExchangeStatus.ACCEPTED && form.getProgressPercent() > 0) {
            exchange.setStatus(ExchangeStatus.IN_PROGRESS);
            if (exchange.getStartedAt() == null) {
                exchange.setStartedAt(LocalDateTime.now());
            }
        }
        exchange.setProgressPercent(form.getProgressPercent());
        exchange.setProgressNote(form.getProgressNote() != null ? form.getProgressNote().trim() : "");
        return exchangeRepository.save(exchange);
    }

    @Transactional
    public Exchange confirmCompletion(Long exchangeId, Long currentUserId) {
        Exchange exchange = getAuthorizedExchange(exchangeId, currentUserId, false);
        if (exchange.getStatus() == ExchangeStatus.COMPLETED || exchange.getStatus() == ExchangeStatus.CANCELLED) {
            throw new BusinessValidationException("This exchange is already closed.");
        }

        if (exchange.getStatus() == ExchangeStatus.ACCEPTED) {
            exchange.setStatus(ExchangeStatus.IN_PROGRESS);
            if (exchange.getStartedAt() == null) {
                exchange.setStartedAt(LocalDateTime.now());
            }
        }

        if (exchange.getInitiator().getId().equals(currentUserId)) {
            if (exchange.isInitiatorConfirmed()) {
                throw new BusinessValidationException("You have already confirmed completion.");
            }
            exchange.setInitiatorConfirmed(true);
        } else if (exchange.getPartner().getId().equals(currentUserId)) {
            if (exchange.isPartnerConfirmed()) {
                throw new BusinessValidationException("You have already confirmed completion.");
            }
            exchange.setPartnerConfirmed(true);
        }

        if (exchange.isInitiatorConfirmed() && exchange.isPartnerConfirmed()) {
            exchange.setStatus(ExchangeStatus.COMPLETED);
            exchange.setProgressPercent(100);
            exchange.setCompletedAt(LocalDateTime.now());

            ExchangeRequest req = exchange.getExchangeRequest();
            req.setStatus(RequestStatus.COMPLETED);
            requestRepository.save(req);

            Exchange saved = exchangeRepository.save(exchange);

            notificationService.notify(
                    exchange.getInitiator(),
                    NotificationType.EXCHANGE_COMPLETED,
                    "Exchange Completed!",
                    "Both participants confirmed completion for " + exchange.getInitiatorTeachSkillName()
                            + " ↔ " + exchange.getPartnerTeachSkillName() + ". You can now leave a review.",
                    "/exchanges/" + saved.getId()
            );
            notificationService.notify(
                    exchange.getPartner(),
                    NotificationType.EXCHANGE_COMPLETED,
                    "Exchange Completed!",
                    "Both participants confirmed completion for " + exchange.getInitiatorTeachSkillName()
                            + " ↔ " + exchange.getPartnerTeachSkillName() + ". You can now leave a review.",
                    "/exchanges/" + saved.getId()
            );
            return saved;
        } else {
            Exchange saved = exchangeRepository.save(exchange);
            User other = exchange.getOtherParticipant(currentUserId);
            notificationService.notify(
                    other,
                    NotificationType.EXCHANGE_STARTED,
                    "Completion Confirmation Needed",
                    "Your partner marked the exchange (" + exchange.getInitiatorTeachSkillName() + " ↔ "
                            + exchange.getPartnerTeachSkillName() + ") as completed. Confirm on your side to finalize.",
                    "/exchanges/" + saved.getId()
            );
            return saved;
        }
    }
}
