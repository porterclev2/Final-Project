package assessment;

import java.time.Instant;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ThreatLevel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class Assessment {

    @Id
    private String objectId;
    @Enumerated(EnumType.STRING)
    private ObjectKind kind;
    private String name;
    private Instant approachTime;
    private Double diameterMeters;
    private Double missDistanceKm;
    private Double velocityKps;
    private boolean hazardous;
    private Double impactEnergyKt;
    @Enumerated(EnumType.STRING)
    private ThreatLevel level;
    private String rule;
    private String reason;
    private Instant assessedAt;

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public ObjectKind getKind() {
        return kind;
    }

    public void setKind(ObjectKind kind) {
        this.kind = kind;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Instant getApproachTime() {
        return approachTime;
    }

    public void setApproachTime(Instant approachTime) {
        this.approachTime = approachTime;
    }

    public Double getDiameterMeters() {
        return diameterMeters;
    }

    public void setDiameterMeters(Double diameterMeters) {
        this.diameterMeters = diameterMeters;
    }

    public Double getMissDistanceKm() {
        return missDistanceKm;
    }

    public void setMissDistanceKm(Double missDistanceKm) {
        this.missDistanceKm = missDistanceKm;
    }

    public Double getVelocityKps() {
        return velocityKps;
    }

    public void setVelocityKps(Double velocityKps) {
        this.velocityKps = velocityKps;
    }

    public boolean isHazardous() {
        return hazardous;
    }

    public void setHazardous(boolean hazardous) {
        this.hazardous = hazardous;
    }

    public Double getImpactEnergyKt() {
        return impactEnergyKt;
    }

    public void setImpactEnergyKt(Double impactEnergyKt) {
        this.impactEnergyKt = impactEnergyKt;
    }

    public ThreatLevel getLevel() {
        return level;
    }

    public void setLevel(ThreatLevel level) {
        this.level = level;
    }

    public String getRule() {
        return rule;
    }

    public void setRule(String rule) {
        this.rule = rule;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }

    public void setAssessedAt(Instant assessedAt) {
        this.assessedAt = assessedAt;
    }

    public ObjectAssessed toEvent() {
        return ObjectAssessed.of(objectId, kind, name, approachTime, diameterMeters, missDistanceKm, level, rule, reason);
    }
}
