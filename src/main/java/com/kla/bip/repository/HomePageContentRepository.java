package com.kla.bip.repository;

import com.kla.bip.entity.HomePageContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HomePageContentRepository extends JpaRepository<HomePageContent, Long> {
}
