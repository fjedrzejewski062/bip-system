package com.kla.bip.repository;

import com.kla.bip.entity.Subsection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubsectionRepository extends JpaRepository<Subsection, Long> {
    Subsection findBySlug(String slug);
    List<Subsection> findAll();
    List<Subsection> findByNameContainingIgnoreCase(String name);
}
