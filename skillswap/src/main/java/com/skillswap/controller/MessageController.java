package com.skillswap.controller;

import com.skillswap.dto.MessageForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.Message;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.security.CustomUserDetails;
import com.skillswap.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping
    public String inbox(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("conversations", messageService.getUserConversations(principal.getId()));
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("pageTitle", "Messages");
        return "messages/inbox";
    }

    @GetMapping("/{exchangeId}")
    public String conversation(@PathVariable Long exchangeId,
                               @AuthenticationPrincipal CustomUserDetails principal,
                               Model model) {
        Exchange exchange = messageService.getAuthorizedMessagingExchange(exchangeId, principal.getId());
        List<Message> messages = messageService.openConversationAndMarkRead(exchangeId, principal.getId());

        model.addAttribute("exchange", exchange);
        model.addAttribute("partner", exchange.getOtherParticipant(principal.getId()));
        model.addAttribute("messages", messages);
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("messageForm", new MessageForm());
        model.addAttribute("conversations", messageService.getUserConversations(principal.getId()));
        model.addAttribute("pageTitle", "Conversation");
        return "messages/conversation";
    }

    @PostMapping("/{exchangeId}")
    public String sendMessage(@PathVariable Long exchangeId,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              @Valid @ModelAttribute("messageForm") MessageForm form,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Message cannot be empty.");
            return "redirect:/messages/" + exchangeId;
        }
        try {
            messageService.sendMessage(exchangeId, principal.getId(), form.getContent());
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/messages/" + exchangeId;
    }
}
