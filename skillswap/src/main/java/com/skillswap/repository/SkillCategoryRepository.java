package com.skillswap.repository;

import com.skillswap.entity.SkillCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillCategoryRepository extends JpaRepository<SkillCategory, Long> {

    Optional<SkillCategory> findByNameIgnoreCase(String name);

    List<SkillCategory> findByActiveTrueOrderByNameAsc();

    List<SkillCategory> findAllByOrderByNameAsc();
}
