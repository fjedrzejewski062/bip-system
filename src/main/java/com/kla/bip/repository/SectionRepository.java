package com.kla.bip.repository;

import com.kla.bip.entity.Section;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    Section findBySlug(String slug);
    @EntityGraph(attributePaths = "subsections")
    List<Section> findAll();
}
