# SkillSwap — Peer-to-Peer Skill Exchange and Knowledge Sharing Platform

**Tagline:** Exchange Knowledge. Grow Together.

## Tech Stack
- **Backend:** Java 17+, Spring Boot 3.3.5, Spring MVC, Spring Data JPA, Spring Security 6, Bean Validation
- **Frontend:** Thymeleaf, HTML5, CSS3 (Dark-Mode Fintech Theme), Bootstrap 5.3.3 & Bootstrap Icons 1.11.3 (bundled offline via WebJars), Vanilla JavaScript
- **Database:** H2 file-based persistence (`./data/skillswapdb`) — MySQL-ready in `application.properties`
- **Build Tool:** Maven

## Run Locally
```bash
cd skillswap
mvn spring-boot:run
```
Then open: `http://localhost:8080`
H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/skillswapdb`)

## Demo Credentials (Initialized in Phase 2)
- **Admin:** `admin@skillswap.com` / `Admin@123`
- **Students:** `navadeep@skillswap.com`, `student2@skillswap.com`, `student3@skillswap.com` / `Student@123`
