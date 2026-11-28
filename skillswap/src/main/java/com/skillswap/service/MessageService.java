package com.skillswap.service;

import com.skillswap.dto.ConversationSummaryDTO;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.Message;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.NotificationType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.MessageRepository;
import com.skillswap.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MessageService(MessageRepository messageRepository,
                          ExchangeRepository exchangeRepository,
                          UserRepository userRepository,
                          NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryDTO> getUserConversations(Long currentUserId) {
        List<Exchange> exchanges = exchangeRepository.findByParticipantId(currentUserId)
                .stream()
                .filter(e -> e.getStatus() != ExchangeStatus.CANCELLED)
                .toList();

        List<ConversationSummaryDTO> summaries = new ArrayList<>();
        for (Exchange ex : exchanges) {
            ConversationSummaryDTO dto = new ConversationSummaryDTO();
            dto.setExchange(ex);
            dto.setPartner(ex.getOtherParticipant(currentUserId));
            List<Message> msgs = messageRepository.findByExchangeIdWithUsers(ex.getId());
            if (!msgs.isEmpty()) {
                dto.setLastMessage(msgs.get(msgs.size() - 1));
            }
            dto.setUnreadCount(messageRepository.countByExchangeIdAndReceiverIdAndIsReadFalse(ex.getId(), currentUserId));
            summaries.add(dto);
        }
        return summaries;
    }

    @Transactional
    public List<Message> openConversationAndMarkRead(Long exchangeId, Long currentUserId) {
        Exchange exchange = getAuthorizedMessagingExchange(exchangeId, currentUserId);
        messageRepository.markExchangeMessagesAsRead(exchange.getId(), currentUserId);
        return messageRepository.findByExchangeIdWithUsers(exchange.getId());
    }

    @Transactional
    public Message sendMessage(Long exchangeId, Long currentUserId, String rawContent) {
        Exchange exchange = getAuthorizedMessagingExchange(exchangeId, currentUserId);
        if (rawContent == null || rawContent.trim().isEmpty()) {
            throw new BusinessValidationException("Message cannot be empty.");
        }

        User sender = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found."));
        User receiver = exchange.getOtherParticipant(currentUserId);

        Message msg = new Message();
        msg.setExchange(exchange);
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setContent(rawContent.trim());
        msg.setRead(false);

        Message saved = messageRepository.save(msg);

        notificationService.notify(
                receiver,
                NotificationType.MESSAGE_RECEIVED,
                "New Message from " + sender.getFullName(),
                sender.getFullName() + " sent you a message in " + exchange.getInitiatorTeachSkillName()
                        + " ↔ " + exchange.getPartnerTeachSkillName() + ".",
                "/messages/" + exchange.getId()
        );

        return saved;
    }

    @Transactional(readOnly = true)
    public Exchange getAuthorizedMessagingExchange(Long exchangeId, Long currentUserId) {
        Exchange exchange = exchangeRepository.findByIdWithParticipants(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange conversation not found."));

        if (!exchange.isParticipant(currentUserId)) {
            throw new UnauthorizedActionException("Only participants in this exchange can access its conversation.");
        }
        if (exchange.getStatus() == ExchangeStatus.CANCELLED) {
            throw new BusinessValidationException("Messaging is disabled for cancelled exchanges.");
        }
        return exchange;
    }
}
