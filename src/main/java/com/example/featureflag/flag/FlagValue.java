package com.example.featureflag.flag;

import java.time.Instant;

import com.example.featureflag.project.Environment;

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
@Table(name = "flag_values")
public class FlagValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "feature_flag_id", nullable=false)
    private FeatureFlag featureFlag;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "environment_id", nullable=false)
    private Environment environment;

    @Column(name="enabled", nullable=false)
    private Boolean enabled;

    @Column(name="updated_at", nullable=false)
    private Instant updatedAt;

    protected FlagValue() {
    }

    public FlagValue(FeatureFlag featureFlag, Environment environment, Boolean enabled, Instant updatedAt) {
        this.featureFlag = featureFlag;
        this.environment = environment;
        this.enabled = enabled;
        this.updatedAt = updatedAt;
    }
    public void updateEnabled(boolean enabled, Instant updatedAt) {
    this.enabled = enabled;
    this.updatedAt = updatedAt;
}

    public Long getId() {
        return id;
    }
    public FeatureFlag getFeatureFlag() {
        return featureFlag;
    }
    public Environment getEnvironment() {
        return environment;
    }
    public Boolean isEnabled() {
        return enabled;
    }
    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
