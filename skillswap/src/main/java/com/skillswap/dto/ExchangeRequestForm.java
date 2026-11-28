package com.skillswap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ExchangeRequestForm {

    @NotNull(message = "Recipient is required")
    private Long receiverId;

    @NotNull(message = "Please select a skill you will teach")
    private Long offeredSkillId;

    @NotNull(message = "Please select a skill you want to learn")
    private Long requestedSkillId;

    @NotBlank(message = "Please add a personalized message")
    @Size(max = 1000, message = "Message must be under 1000 characters")
    private String message;

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public Long getOfferedSkillId() { return offeredSkillId; }
    public void setOfferedSkillId(Long offeredSkillId) { this.offeredSkillId = offeredSkillId; }

    public Long getRequestedSkillId() { return requestedSkillId; }
    public void setRequestedSkillId(Long requestedSkillId) { this.requestedSkillId = requestedSkillId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
