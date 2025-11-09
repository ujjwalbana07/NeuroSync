package com.neurosync.repository;

import com.neurosync.model.DeveloperContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeveloperContextRepository extends JpaRepository<DeveloperContext, UUID> {
    List<DeveloperContext> findByBranchOrderByTimestampDesc(String branch);
    List<DeveloperContext> findByIssueNumberOrderByTimestampDesc(Integer issueNumber);
}

