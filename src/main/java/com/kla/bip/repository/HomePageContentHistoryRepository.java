package com.kla.bip.repository;

import com.kla.bip.entity.HomePageContentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HomePageContentHistoryRepository extends JpaRepository<HomePageContentHistory, Long> {
    List<HomePageContentHistory> findAllByHomePageContentIdOrderByTimestampDesc(Long homePageContentId);
    List<HomePageContentHistory> findAllByOrderByTimestampDesc();
}
