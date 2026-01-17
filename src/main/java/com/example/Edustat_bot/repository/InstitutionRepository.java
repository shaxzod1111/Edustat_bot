package com.example.Edustat_bot.repository;

import com.example.Edustat_bot.entity.Institution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstitutionRepository extends JpaRepository<Institution, Long> {
    List<Institution> findByCategoryOrderByDisplayOrderAsc(String category);
    Institution findByPollTypeAndPollId(String pollType, String pollId);

    List<Institution> findByCategory(String category);

    List<Institution> findByNameContainingIgnoreCase(String name);
}
