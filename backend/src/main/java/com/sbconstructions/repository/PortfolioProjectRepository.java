package com.sbconstructions.repository;

import com.sbconstructions.entity.PortfolioProject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PortfolioProjectRepository extends JpaRepository<PortfolioProject, UUID> {
    List<PortfolioProject> findByPublishedTrueOrderByFeaturedDescCreatedAtDesc();
    List<PortfolioProject> findAllByOrderByCreatedAtDesc();
    Optional<PortfolioProject> findBySlugAndPublishedTrue(String slug);
    Optional<PortfolioProject> findByIdAndPublishedTrue(UUID id);
}
