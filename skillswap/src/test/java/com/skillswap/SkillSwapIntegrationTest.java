package com.skillswap;

import com.skillswap.dto.ExchangeRequestForm;
import com.skillswap.dto.MatchResultDTO;
import com.skillswap.dto.RegisterRequest;
import com.skillswap.dto.ReviewForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.User;
import com.skillswap.entity.UserSkill;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.SkillType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.UserRepository;
import com.skillswap.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:skillswap_test_db;DB_CLOSE_DELAY=-1"
})
@Transactional
class SkillSwapIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private SkillService skillService;

    @Autowired
    private ExchangeRequestService requestService;

    @Autowired
    private ExchangeService exchangeService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private ReviewService reviewService;

    @Test
    void publicPagesAreAccessible() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("navadeep@skillswap.com")
    void studentPagesLoadAndAdminRoutesAreBlocked() throws Exception {
        mockMvc.perform(get("/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/discover")).andExpect(status().isOk());
        mockMvc.perform(get("/skills")).andExpect(status().isOk());
        mockMvc.perform(get("/exchanges")).andExpect(status().isOk());
        mockMvc.perform(get("/requests/received")).andExpect(status().isOk());
        mockMvc.perform(get("/messages")).andExpect(status().isOk());
        mockMvc.perform(get("/notifications")).andExpect(status().isOk());
        mockMvc.perform(get("/reviews")).andExpect(status().isOk());
        mockMvc.perform(get("/help")).andExpect(status().isOk());

        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("admin@skillswap.com")
    void adminRoutesLoadForAdminRole() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/users")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/skills")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/exchanges")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/reports")).andExpect(status().isOk());
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Duplicate User");
        req.setEmail("navadeep@skillswap.com");
        req.setPassword("Student@123");
        req.setConfirmPassword("Student@123");
        req.setCollegeOrOrganization("Test College");
        req.setLocation("Hyderabad");
        req.setBio("Test");

        assertThrows(BusinessValidationException.class, () -> authService.registerStudent(req));
    }

    @Test
    void matchingEngineDetectsMutualMatchesAndExcludesSelf() {
        User navadeep = userRepository.findByEmailIgnoreCase("navadeep@skillswap.com").orElseThrow();
        List<MatchResultDTO> matches = matchingService.findMatches(
                navadeep.getId(), null, null, null, null, null, "best_match"
        );

        assertFalse(matches.isEmpty());
        assertTrue(matches.stream().noneMatch(m -> m.getUser().getId().equals(navadeep.getId())));
        assertTrue(matches.get(0).isMutualMatch());
        assertTrue(matches.get(0).getMatchScore() >= 70);
    }

    @Test
    void exchangeDualConfirmationAndSecurityChecks() {
        User student2 = userRepository.findByEmailIgnoreCase("student2@skillswap.com").orElseThrow();
        User student4 = userRepository.findByEmailIgnoreCase("student4@skillswap.com").orElseThrow();

        UserSkill s2Teach = skillService.getUserSkillsByType(student2.getId(), SkillType.TEACH).get(0);
        UserSkill s4Teach = skillService.getUserSkillsByType(student4.getId(), SkillType.TEACH).get(0);

        ExchangeRequestForm form = new ExchangeRequestForm();
        form.setReceiverId(student4.getId());
        form.setOfferedSkillId(s2Teach.getId());
        form.setRequestedSkillId(s4Teach.getId());
        form.setMessage("Let's swap design skills!");

        var savedReq = requestService.sendRequest(student2.getId(), form);
        Exchange exchange = requestService.acceptRequest(savedReq.getId(), student4.getId());

        // Non-participant cannot message
        User student3 = userRepository.findByEmailIgnoreCase("student3@skillswap.com").orElseThrow();
        assertThrows(UnauthorizedActionException.class,
                () -> messageService.sendMessage(exchange.getId(), student3.getId(), "Unauthorized"));

        // First confirmation keeps exchange IN_PROGRESS
        Exchange afterFirst = exchangeService.confirmCompletion(exchange.getId(), student2.getId());
        assertEquals(ExchangeStatus.IN_PROGRESS, afterFirst.getStatus());
        assertTrue(afterFirst.isAwaitingConfirmation());

        // Cannot review before both confirm
        ReviewForm reviewForm = new ReviewForm();
        reviewForm.setExchangeId(exchange.getId());
        reviewForm.setRating(5);
        reviewForm.setComment("Great!");
        assertThrows(BusinessValidationException.class, () -> reviewService.submitReview(student2.getId(), reviewForm));

        // Second confirmation completes the exchange
        Exchange afterSecond = exchangeService.confirmCompletion(exchange.getId(), student4.getId());
        assertEquals(ExchangeStatus.COMPLETED, afterSecond.getStatus());
        assertEquals(100, afterSecond.getProgressPercent());

        // Review succeeds after completion and rejects duplicate
        reviewService.submitReview(student2.getId(), reviewForm);
        assertThrows(BusinessValidationException.class, () -> reviewService.submitReview(student2.getId(), reviewForm));
    }
}
