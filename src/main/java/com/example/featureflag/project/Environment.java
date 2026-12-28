package com.example.featureflag.project;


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
@Table(name = "environments")
public class Environment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
   
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name="name", nullable = false  ,length=120)
    private String name;

    @Column(name="env_key", length=64, nullable=false)
    private String envKey;

    protected Environment() {
    }

    public Environment(String envKey, String name, Project project) {
        this.envKey = envKey;
        this.name = name;
        this.project = project;
    }

    public Long getId() {
        return id;
    }

    public String getEnvKey() {
        return envKey;
    }

    public String getName() {
        return name;
    }
    public Project getProject() {
        return project;
    }

}
