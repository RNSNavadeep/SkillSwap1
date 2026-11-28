package com.skillswap.config;

import com.skillswap.entity.*;
import com.skillswap.enums.*;
import com.skillswap.repository.*;
import com.skillswap.util.SkillNormalizationUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final ExchangeRequestRepository exchangeRequestRepository;
    private final ExchangeRepository exchangeRepository;
    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           SkillCategoryRepository categoryRepository,
                           SkillRepository skillRepository,
                           UserSkillRepository userSkillRepository,
                           ExchangeRequestRepository exchangeRequestRepository,
                           ExchangeRepository exchangeRepository,
                           MessageRepository messageRepository,
                           NotificationRepository notificationRepository,
                           ReviewRepository reviewRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.exchangeRequestRepository = exchangeRequestRepository;
        this.exchangeRepository = exchangeRepository;
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        SkillCategory techCat = ensureCategory("Programming & Tech", "Software engineering, backend, web, and data science.", "bi-code-slash");
        SkillCategory designCat = ensureCategory("Design & Creative", "UI/UX, product design, graphics, and visual systems.", "bi-palette");
        SkillCategory mediaCat = ensureCategory("Media & Content", "Video editing, photography, and digital storytelling.", "bi-camera-reels");
        SkillCategory businessCat = ensureCategory("Marketing & Growth", "Digital marketing, SEO, analytics, and product strategy.", "bi-graph-up-arrow");
        SkillCategory commCat = ensureCategory("Communication & Soft Skills", "Public speaking, technical writing, and interview prep.", "bi-chat-quote");

        User admin = ensureUser(
                "SkillSwap Administrator",
                "admin@skillswap.com",
                "Admin@123",
                Role.ROLE_ADMIN,
                "SkillSwap Platform",
                "Bengaluru, India",
                "Platform administrator overseeing community quality, skill taxonomy, and peer exchange analytics."
        );

        User navadeep = ensureUser(
                "Navadeep Rudrakshula",
                "navadeep@skillswap.com",
                "Student@123",
                Role.ROLE_USER,
                "National Institute of Technology",
                "Hyderabad, India",
                "Computer Science student passionate about Java, Spring Boot, and Python. Looking to master UI/UX Design and product prototyping."
        );

        User student2 = ensureUser(
                "Ananya Sharma",
                "student2@skillswap.com",
                "Student@123",
                Role.ROLE_USER,
                "IIT Delhi Design Studio",
                "New Delhi, India",
                "Product designer who loves crafting clean interfaces in Figma and wants to build full-stack prototypes with Python."
        );

        User student3 = ensureUser(
                "Rohan Verma",
                "student3@skillswap.com",
                "Student@123",
                Role.ROLE_USER,
                "BITS Pilani",
                "Pune, India",
                "Data analyst and debate club lead helping peers with SQL/Data Analysis while learning backend Java and Python."
        );

        User student4 = ensureUser(
                "Meera Nair",
                "student4@skillswap.com",
                "Student@123",
                Role.ROLE_USER,
                "NID Ahmedabad",
                "Ahmedabad, India",
                "Visual storyteller specializing in brand graphics and photography. Curious about UX systems and digital marketing."
        );

        User student5 = ensureUser(
                "Kabir Patel",
                "student5@skillswap.com",
                "Student@123",
                Role.ROLE_USER,
                "VIT Vellore",
                "Chennai, India",
                "Video editor and campus creator growing tech clubs. Looking for structured mentorship in Java and Web Development."
        );

        // Skills
        Skill python = ensureSkill("Python", techCat);
        Skill java = ensureSkill("Java", techCat);
        Skill webDev = ensureSkill("Web Development", techCat);
        Skill dataAnalysis = ensureSkill("Data Analysis", techCat);
        Skill uiUx = ensureSkill("UI/UX Design", designCat);
        Skill figma = ensureSkill("Figma", designCat);
        Skill graphicDesign = ensureSkill("Graphic Design", designCat);
        Skill videoEditing = ensureSkill("Video Editing", mediaCat);
        Skill photography = ensureSkill("Photography", mediaCat);
        Skill digitalMarketing = ensureSkill("Digital Marketing", businessCat);
        Skill communication = ensureSkill("Communication Skills", commCat);

        // Navadeep's Skills
        UserSkill navPython = ensureUserSkill(navadeep, python, SkillType.TEACH, ProficiencyLevel.EXPERT, "3+ years",
                "Backend scripting, OOP, automation, and algorithmic problem solving.");
        UserSkill navJava = ensureUserSkill(navadeep, java, SkillType.TEACH, ProficiencyLevel.ADVANCED, "2+ years",
                "Core Java, Spring Boot REST/MVC applications, and clean architecture.");
        ensureUserSkill(navadeep, webDev, SkillType.TEACH, ProficiencyLevel.ADVANCED, "2 years",
                "HTML5, CSS3, Bootstrap, and server-rendered web apps.");
        UserSkill navLearnUiUx = ensureUserSkill(navadeep, uiUx, SkillType.LEARN, ProficiencyLevel.INTERMEDIATE, "Beginner",
                "Want to learn user flows, wireframing, and clean SaaS dashboard design.");
        ensureUserSkill(navadeep, figma, SkillType.LEARN, ProficiencyLevel.BEGINNER, "New",
                "Build reusable component libraries and interactive mockups.");
        ensureUserSkill(navadeep, dataAnalysis, SkillType.LEARN, ProficiencyLevel.INTERMEDIATE, "Basics",
                "Exploratory data analysis and visual reporting.");

        // Student 2 (Ananya) - Mutual Match with Navadeep
        UserSkill s2UiUx = ensureUserSkill(student2, uiUx, SkillType.TEACH, ProficiencyLevel.EXPERT, "3 years",
                "Design systems, usability heuristics, and mobile-first UX architecture.");
        UserSkill s2Figma = ensureUserSkill(student2, figma, SkillType.TEACH, ProficiencyLevel.EXPERT, "3 years",
                "Auto-layout, prototyping, design tokens, and developer handoff.");
        UserSkill s2LearnPython = ensureUserSkill(student2, python, SkillType.LEARN, ProficiencyLevel.INTERMEDIATE, "Basics",
                "Automate design workflows and learn backend API fundamentals.");
        ensureUserSkill(student2, webDev, SkillType.LEARN, ProficiencyLevel.BEGINNER, "New",
                "Understand HTML/CSS/Bootstrap implementation of my Figma designs.");

        // Student 3 (Rohan) - Mutual Match with Navadeep
        UserSkill s3Data = ensureUserSkill(student3, dataAnalysis, SkillType.TEACH, ProficiencyLevel.ADVANCED, "2 years",
                "Pandas, SQL metrics, dashboards, and hypothesis testing.");
        ensureUserSkill(student3, communication, SkillType.TEACH, ProficiencyLevel.EXPERT, "4 years",
                "Structured storytelling, technical presentations, and mock interviews.");
        UserSkill s3LearnPython = ensureUserSkill(student3, python, SkillType.LEARN, ProficiencyLevel.ADVANCED, "1 year",
                "Write cleaner object-oriented Python modules for analytics pipelines.");
        ensureUserSkill(student3, java, SkillType.LEARN, ProficiencyLevel.BEGINNER, "New",
                "Learn Java fundamentals for backend engineering interviews.");

        // Student 4 (Meera)
        ensureUserSkill(student4, graphicDesign, SkillType.TEACH, ProficiencyLevel.EXPERT, "3 years",
                "Brand identity, typography, and social campaign assets.");
        ensureUserSkill(student4, photography, SkillType.TEACH, ProficiencyLevel.ADVANCED, "2 years",
                "Portrait lighting, composition, and Lightroom color grading.");
        ensureUserSkill(student4, uiUx, SkillType.LEARN, ProficiencyLevel.INTERMEDIATE, "6 months",
                "Transition from static graphics to interactive product UX.");
        ensureUserSkill(student4, digitalMarketing, SkillType.LEARN, ProficiencyLevel.BEGINNER, "New",
                "Learn growth funnels and content performance analytics.");

        // Student 5 (Kabir) - One-way match with Navadeep
        UserSkill s5Video = ensureUserSkill(student5, videoEditing, SkillType.TEACH, ProficiencyLevel.ADVANCED, "2.5 years",
                "Premiere Pro pacing, motion graphics, and campus event reels.");
        ensureUserSkill(student5, digitalMarketing, SkillType.TEACH, ProficiencyLevel.INTERMEDIATE, "1.5 years",
                "Short-form content strategy and community growth.");
        ensureUserSkill(student5, java, SkillType.LEARN, ProficiencyLevel.INTERMEDIATE, "6 months",
                "Master OOP and Spring Boot project architecture.");
        ensureUserSkill(student5, webDev, SkillType.LEARN, ProficiencyLevel.BEGINNER, "New",
                "Build a personal portfolio website from scratch.");

        // Seed demo exchanges, requests, messages, reviews, notifications once
        if (exchangeRequestRepository.count() == 0) {
            seedWorkflowData(admin, navadeep, student2, student3, student5,
                    navPython, navJava, navLearnUiUx, s2UiUx, s2Figma, s2LearnPython, s3Data, s3LearnPython, s5Video);
        }
    }

    private void seedWorkflowData(User admin, User navadeep, User student2, User student3, User student5,
                                  UserSkill navPython, UserSkill navJava, UserSkill navLearnUiUx,
                                  UserSkill s2UiUx, UserSkill s2Figma, UserSkill s2LearnPython,
                                  UserSkill s3Data, UserSkill s3LearnPython, UserSkill s5Video) {
        // 1. Active IN_PROGRESS Exchange between Navadeep and Ananya (student2)
        ExchangeRequest acceptedReq = new ExchangeRequest();
        acceptedReq.setSender(navadeep);
        acceptedReq.setReceiver(student2);
        acceptedReq.setOfferedSkill(navPython);
        acceptedReq.setRequestedSkill(s2UiUx);
        acceptedReq.setMessage("Hi Ananya! I would love to teach you Python OOP & scripting in exchange for a UI/UX design review of my SaaS project.");
        acceptedReq.setStatus(RequestStatus.ACCEPTED);
        acceptedReq = exchangeRequestRepository.save(acceptedReq);

        Exchange activeExchange = new Exchange();
        activeExchange.setExchangeRequest(acceptedReq);
        activeExchange.setInitiator(navadeep);
        activeExchange.setPartner(student2);
        activeExchange.setInitiatorTeachSkillName("Python");
        activeExchange.setPartnerTeachSkillName("UI/UX Design");
        activeExchange.setStatus(ExchangeStatus.IN_PROGRESS);
        activeExchange.setProgressPercent(60);
        activeExchange.setProgressNote("Completed 3 of 5 sessions: Python functions & Figma wireframes covered.");
        activeExchange.setStartedAt(LocalDateTime.now().minusDays(4));
        activeExchange = exchangeRepository.save(activeExchange);

        createMessage(activeExchange, navadeep, student2, "Hey Ananya! Excited to kick off our Python <-> UI/UX swap.", true, LocalDateTime.now().minusDays(4));
        createMessage(activeExchange, student2, navadeep, "Same here! I shared the wireframe checklist. Ready for Python decorators tomorrow?", true, LocalDateTime.now().minusDays(3));
        createMessage(activeExchange, student2, navadeep, "Also, I uploaded my updated Figma component kit—let me know what you think!", false, LocalDateTime.now().minusHours(5));

        // 2. COMPLETED Exchange between Navadeep and Rohan (student3) with mutual reviews
        ExchangeRequest completedReq = new ExchangeRequest();
        completedReq.setSender(student3);
        completedReq.setReceiver(navadeep);
        completedReq.setOfferedSkill(s3Data);
        completedReq.setRequestedSkill(navPython);
        completedReq.setMessage("Hey Navadeep, can we swap Data Analysis fundamentals for clean OOP Python patterns?");
        completedReq.setStatus(RequestStatus.COMPLETED);
        completedReq = exchangeRequestRepository.save(completedReq);

        Exchange completedExchange = new Exchange();
        completedExchange.setExchangeRequest(completedReq);
        completedExchange.setInitiator(student3);
        completedExchange.setPartner(navadeep);
        completedExchange.setInitiatorTeachSkillName("Data Analysis");
        completedExchange.setPartnerTeachSkillName("Python");
        completedExchange.setStatus(ExchangeStatus.COMPLETED);
        completedExchange.setProgressPercent(100);
        completedExchange.setProgressNote("All 4 sessions completed and capstone mini-project reviewed.");
        completedExchange.setInitiatorConfirmed(true);
        completedExchange.setPartnerConfirmed(true);
        completedExchange.setStartedAt(LocalDateTime.now().minusDays(18));
        completedExchange.setCompletedAt(LocalDateTime.now().minusDays(6));
        completedExchange = exchangeRepository.save(completedExchange);

        Review r1 = new Review();
        r1.setExchange(completedExchange);
        r1.setReviewer(student3);
        r1.setReviewedUser(navadeep);
        r1.setRating(5);
        r1.setComment("Navadeep explains Python OOP and clean code with crystal-clear real examples. Fantastic mentor!");
        reviewRepository.save(r1);

        Review r2 = new Review();
        r2.setExchange(completedExchange);
        r2.setReviewer(navadeep);
        r2.setReviewedUser(student3);
        r2.setRating(5);
        r2.setComment("Rohan's Data Analysis walkthroughs saved me hours. Super patient and well-prepared.");
        reviewRepository.save(r2);

        // 3. PENDING Incoming Request from Kabir (student5) to Navadeep
        ExchangeRequest pendingIncoming = new ExchangeRequest();
        pendingIncoming.setSender(student5);
        pendingIncoming.setReceiver(navadeep);
        pendingIncoming.setOfferedSkill(s5Video);
        pendingIncoming.setRequestedSkill(navJava);
        pendingIncoming.setMessage("Hi Navadeep! I can help you edit crisp demo videos for your college projects in return for Java Spring Boot guidance.");
        pendingIncoming.setStatus(RequestStatus.PENDING);
        pendingIncoming = exchangeRequestRepository.save(pendingIncoming);

        // 4. PENDING Outgoing Request from Navadeep to Ananya for Figma
        ExchangeRequest pendingOutgoing = new ExchangeRequest();
        pendingOutgoing.setSender(navadeep);
        pendingOutgoing.setReceiver(student2);
        pendingOutgoing.setOfferedSkill(navJava);
        pendingOutgoing.setRequestedSkill(s2Figma);
        pendingOutgoing.setMessage("Would you also be open to a short Figma prototyping sprint after our current swap?");
        pendingOutgoing.setStatus(RequestStatus.PENDING);
        exchangeRequestRepository.save(pendingOutgoing);

        // Notifications for Navadeep
        createNotification(navadeep, NotificationType.REQUEST_RECEIVED,
                "New Exchange Request from Kabir Patel",
                "Kabir offered Video Editing in exchange for Java.",
                "/requests/received", false);

        createNotification(navadeep, NotificationType.MESSAGE_RECEIVED,
                "New Message from Ananya Sharma",
                "Ananya sent a message in your Python ↔ UI/UX Design exchange.",
                "/messages/" + activeExchange.getId(), false);

        createNotification(navadeep, NotificationType.REVIEW_RECEIVED,
                "New 5-Star Review from Rohan Verma",
                "Rohan left feedback on your completed Data Analysis ↔ Python exchange.",
                "/reviews", true);

        createNotification(admin, NotificationType.EXCHANGE_COMPLETED,
                "Platform Milestone",
                "An exchange between Rohan Verma and Navadeep Rudrakshula was completed.",
                "/admin/exchanges", true);
    }

    private SkillCategory ensureCategory(String name, String description, String iconClass) {
        return categoryRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            SkillCategory c = new SkillCategory();
            c.setName(name);
            c.setDescription(description);
            c.setIconClass(iconClass);
            c.setActive(true);
            return categoryRepository.save(c);
        });
    }

    private User ensureUser(String fullName, String email, String rawPassword, Role role,
                            String college, String location, String bio) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User();
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setRole(role);
            u.setCollegeOrOrganization(college);
            u.setLocation(location);
            u.setBio(bio);
            u.setActive(true);
            return userRepository.save(u);
        });
    }

    private Skill ensureSkill(String name, SkillCategory category) {
        String normalized = SkillNormalizationUtil.normalize(name);
        return skillRepository.findByNormalizedName(normalized).orElseGet(() -> {
            Skill s = new Skill();
            s.setName(name);
            s.setCategory(category);
            return skillRepository.save(s);
        });
    }

    private UserSkill ensureUserSkill(User user, Skill skill, SkillType type,
                                      ProficiencyLevel level, String exp, String descOrGoal) {
        return userSkillRepository.findByUserIdAndSkillTypeWithSkill(user.getId(), type)
                .stream()
                .filter(us -> us.getSkill().getId().equals(skill.getId()))
                .findFirst()
                .orElseGet(() -> {
                    UserSkill us = new UserSkill();
                    us.setUser(user);
                    us.setSkill(skill);
                    us.setSkillType(type);
                    us.setProficiencyLevel(level);
                    us.setExperienceLevel(exp);
                    us.setDescriptionOrGoal(descOrGoal);
                    return userSkillRepository.save(us);
                });
    }

    private void createMessage(Exchange exchange, User sender, User receiver, String content, boolean isRead, LocalDateTime sentAt) {
        Message m = new Message();
        m.setExchange(exchange);
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setContent(content);
        m.setRead(isRead);
        m.setSentAt(sentAt);
        messageRepository.save(m);
    }

    private void createNotification(User user, NotificationType type, String title, String description, String targetUrl, boolean isRead) {
        Notification n = new Notification();
        n.setUser(user);
        n.setType(type);
        n.setTitle(title);
        n.setDescription(description);
        n.setTargetUrl(targetUrl);
        n.setRead(isRead);
        notificationRepository.save(n);
    }
}
