package com.skillswap.service;

import com.skillswap.dto.ExchangeRequestForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeRequest;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.NotificationType;
import com.skillswap.enums.RequestStatus;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ExchangeRequestRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExchangeRequestService {

    private final ExchangeRequestRepository requestRepository;
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final NotificationService notificationService;

    public ExchangeRequestService(ExchangeRequestRepository requestRepository,
                                  ExchangeRepository exchangeRepository,
                                  UserRepository userRepository,
                                  UserSkillRepository userSkillRepository,
                                  NotificationService notificationService) {
        this.requestRepository = requestRepository;
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ExchangeRequest sendRequest(Long senderId, ExchangeRequestForm form) {
        if (senderId.equals(form.getReceiverId())) {
            throw new BusinessValidationException("You cannot send an exchange request to yourself.");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender account not found."));
        User receiver = userRepository.findById(form.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient user not found."));

        if (!receiver.isActive()) {
            throw new BusinessValidationException("This user account is currently inactive.");
        }

        UserSkill offeredSkill = userSkillRepository.findById(form.getOfferedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Offered skill not found."));
        UserSkill requestedSkill = userSkillRepository.findById(form.getRequestedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Requested skill not found."));

        if (!offeredSkill.getUser().getId().equals(senderId) || offeredSkill.getSkillType() != SkillType.TEACH) {
            throw new BusinessValidationException("The offered skill must belong to your 'Skills I Can Teach' list.");
        }
        if (!requestedSkill.getUser().getId().equals(receiver.getId()) || requestedSkill.getSkillType() != SkillType.TEACH) {
            throw new BusinessValidationException("The requested skill must belong to the recipient's teaching skills.");
        }

        boolean duplicate = requestRepository.existsBySenderIdAndReceiverIdAndOfferedSkillIdAndRequestedSkillIdAndStatus(
                senderId, receiver.getId(), offeredSkill.getId(), requestedSkill.getId(), RequestStatus.PENDING
        );
        if (duplicate) {
            throw new BusinessValidationException("You already have a pending request for this exact skill exchange.");
        }

        ExchangeRequest req = new ExchangeRequest();
        req.setSender(sender);
        req.setReceiver(receiver);
        req.setOfferedSkill(offeredSkill);
        req.setRequestedSkill(requestedSkill);
        req.setMessage(form.getMessage().trim());
        req.setStatus(RequestStatus.PENDING);

        ExchangeRequest saved = requestRepository.save(req);

        notificationService.notify(
                receiver,
                NotificationType.REQUEST_RECEIVED,
                "New Exchange Request from " + sender.getFullName(),
                sender.getFullName() + " offered " + offeredSkill.getSkill().getName()
                        + " in exchange for " + requestedSkill.getSkill().getName() + ".",
                "/requests/" + saved.getId()
        );

        return saved;
    }

    @Transactional(readOnly = true)
    public List<ExchangeRequest> getReceivedRequests(Long userId) {
        return requestRepository.findReceivedByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<ExchangeRequest> getSentRequests(Long userId) {
        return requestRepository.findSentByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<ExchangeRequest> getPendingRequestsForUser(Long userId) {
        return requestRepository.findByParticipantAndStatus(userId, RequestStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public ExchangeRequest getAuthorizedDetails(Long requestId, Long currentUserId, boolean isAdmin) {
        ExchangeRequest req = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found."));
        if (!isAdmin && !req.getSender().getId().equals(currentUserId) && !req.getReceiver().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("You are not authorized to view this exchange request.");
        }
        return req;
    }

    @Transactional
    public Exchange acceptRequest(Long requestId, Long currentUserId) {
        ExchangeRequest req = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found."));

        if (!req.getReceiver().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the recipient can accept this request.");
        }
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new BusinessValidationException("Only pending requests can be accepted.");
        }

        req.setStatus(RequestStatus.ACCEPTED);
        requestRepository.save(req);

        Exchange exchange = new Exchange();
        exchange.setExchangeRequest(req);
        exchange.setInitiator(req.getSender());
        exchange.setPartner(req.getReceiver());
        exchange.setInitiatorTeachSkillName(req.getOfferedSkill().getSkill().getName());
        exchange.setPartnerTeachSkillName(req.getRequestedSkill().getSkill().getName());
        exchange.setStatus(ExchangeStatus.ACCEPTED);
        exchange.setProgressPercent(0);
        exchange.setProgressNote("Exchange agreed. Click 'Start Exchange' when ready to begin sessions.");
        Exchange savedExchange = exchangeRepository.save(exchange);

        notificationService.notify(
                req.getSender(),
                NotificationType.REQUEST_ACCEPTED,
                "Exchange Request Accepted!",
                req.getReceiver().getFullName() + " accepted your request ("
                        + exchange.getInitiatorTeachSkillName() + " ↔ " + exchange.getPartnerTeachSkillName() + ").",
                "/exchanges/" + savedExchange.getId()
        );
        notificationService.notify(
                req.getReceiver(),
                NotificationType.REQUEST_ACCEPTED,
                "Exchange Created",
                "You accepted " + req.getSender().getFullName() + "'s exchange request.",
                "/exchanges/" + savedExchange.getId()
        );

        return savedExchange;
    }

    @Transactional
    public void rejectRequest(Long requestId, Long currentUserId) {
        ExchangeRequest req = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found."));

        if (!req.getReceiver().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the recipient can reject this request.");
        }
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new BusinessValidationException("Only pending requests can be rejected.");
        }

        req.setStatus(RequestStatus.REJECTED);
        requestRepository.save(req);

        notificationService.notify(
                req.getSender(),
                NotificationType.REQUEST_REJECTED,
                "Exchange Request Declined",
                req.getReceiver().getFullName() + " declined your request for "
                        + req.getRequestedSkill().getSkill().getName() + ".",
                "/requests/" + req.getId()
        );
    }

    @Transactional
    public void cancelRequest(Long requestId, Long currentUserId) {
        ExchangeRequest req = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange request not found."));

        if (!req.getSender().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("Only the sender can cancel this request.");
        }
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new BusinessValidationException("Only pending requests can be cancelled.");
        }

        req.setStatus(RequestStatus.CANCELLED);
        requestRepository.save(req);
    }
}
