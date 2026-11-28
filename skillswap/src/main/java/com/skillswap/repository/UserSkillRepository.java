package com.skillswap.repository;

import com.skillswap.entity.UserSkill;
import com.skillswap.enums.SkillType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    @Query("SELECT us FROM UserSkill us JOIN FETCH us.skill s JOIN FETCH s.category WHERE us.user.id = :userId ORDER BY us.createdAt DESC")
    List<UserSkill> findByUserIdWithSkill(@Param("userId") Long userId);

    @Query("SELECT us FROM UserSkill us JOIN FETCH us.skill s JOIN FETCH s.category WHERE us.user.id = :userId AND us.skillType = :skillType ORDER BY us.createdAt DESC")
    List<UserSkill> findByUserIdAndSkillTypeWithSkill(@Param("userId") Long userId, @Param("skillType") SkillType skillType);

    boolean existsByUserIdAndSkillIdAndSkillType(Long userId, Long skillId, SkillType skillType);

    Optional<UserSkill> findByIdAndUserId(Long id, Long userId);

    long countByUserIdAndSkillType(Long userId, SkillType skillType);

    @Query("SELECT us.skill.name, COUNT(us) FROM UserSkill us WHERE us.skillType = :skillType GROUP BY us.skill.name ORDER BY COUNT(us) DESC")
    List<Object[]> findTopSkillsByType(@Param("skillType") SkillType skillType);

    @Query("SELECT us FROM UserSkill us JOIN FETCH us.user u JOIN FETCH us.skill s JOIN FETCH s.category ORDER BY us.createdAt DESC")
    List<UserSkill> findAllWithUserAndSkill();
}
