package com.sbconstructions.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "portfolio_images")
public class PortfolioImage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_project_id", nullable = false)
    private PortfolioProject portfolioProject;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 200)
    private String caption;

    @Column(name = "image_type", nullable = false, length = 40)
    private String imageType = "GALLERY";

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public PortfolioProject getPortfolioProject() { return portfolioProject; }
    public void setPortfolioProject(PortfolioProject portfolioProject) { this.portfolioProject = portfolioProject; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    public String getImageType() { return imageType; }
    public void setImageType(String imageType) { this.imageType = imageType; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
}
