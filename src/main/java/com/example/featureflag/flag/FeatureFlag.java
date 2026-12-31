package com.example.featureflag.flag;

import java.time.Instant;
import com.example.featureflag.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "feature_flags")
public class FeatureFlag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name="flag_key", length=100, nullable=false)
    private String flagKey;

    @Column(name="name", length=150, nullable=false)
    private String name;

    @Column(name="description", length=500)
    private String description;

    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="project_id", nullable=false)
    private Project project;

   @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    

    protected FeatureFlag() {
    }

    public FeatureFlag(String flagKey,String name, String description, Project project , Instant createdAt) {
        this.flagKey = flagKey;
        this.name = name;
        this.description = description;
        this.project = project;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }       

    public String getFlagKey() {
        return flagKey;
    }

    public String getDescription() {
        return description;
    }   


    public Project getProject() {
        return project;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    public String getName() {
        return name;
    }

}
