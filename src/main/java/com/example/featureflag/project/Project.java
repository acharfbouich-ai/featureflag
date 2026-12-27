package com.example.featureflag.project;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public class Project {

    @Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
   
    @Column(name="project_Key", length=64, nullable=false, unique=true)
    private String projectKey;

    @Column(name="name", nullable = false  ,length=120)
    private String name;

    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    protected Project() {
    }
    public Project(String projectKey, String name, Instant createdAt) {
        this.projectKey = projectKey;
        this.name = name;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getProjectKey() {
        return projectKey;
    }

    public String getName() {
        return name;
    }


    public Instant getCreatedAt() {
        return createdAt;
    }



}
