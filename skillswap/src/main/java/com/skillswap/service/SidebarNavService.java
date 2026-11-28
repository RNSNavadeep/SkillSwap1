package com.skillswap.service;

import com.skillswap.dto.SidebarNavDTO;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.RequestStatus;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ExchangeRequestRepository;
import com.skillswap.repository.MessageRepository;
import com.skillswap.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SidebarNavService {

    private final ExchangeRequestRepository exchangeRequestRepository;
    private final ExchangeRepository exchangeRepository;
    private final NotificationRepository notificationRepository;
    private final MessageRepository messageRepository;

    public SidebarNavService(ExchangeRequestRepository exchangeRequestRepository,
                             ExchangeRepository exchangeRepository,
                             NotificationRepository notificationRepository,
                             MessageRepository messageRepository) {
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.exchangeRepository = exchangeRepository;
        this.notificationRepository = notificationRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional(readOnly = true)
    public SidebarNavDTO getCountsForUser(Long userId) {
        SidebarNavDTO dto = new SidebarNavDTO();
        dto.setPendingRequestsCount(
                exchangeRequestRepository.countByParticipantAndStatus(userId, RequestStatus.PENDING)
        );
        dto.setActiveExchangesCount(
                exchangeRepository.countByParticipantIdAndStatuses(
                        userId, List.of(ExchangeStatus.ACCEPTED, ExchangeStatus.IN_PROGRESS)
                )
        );
        dto.setAwaitingConfirmationCount(
                exchangeRepository.countAwaitingConfirmationByParticipantId(userId)
        );
        dto.setCompletedExchangesCount(
                exchangeRepository.countByParticipantIdAndStatuses(
                        userId, List.of(ExchangeStatus.COMPLETED)
                )
        );
        dto.setUnreadNotificationsCount(
                notificationRepository.countByUserIdAndIsReadFalse(userId)
        );
        dto.setUnreadMessagesCount(
                messageRepository.countByReceiverIdAndIsReadFalse(userId)
        );
        return dto;
    }
}
