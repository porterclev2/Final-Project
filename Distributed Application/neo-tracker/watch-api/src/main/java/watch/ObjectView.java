package watch;

import java.time.Instant;

import common.events.ObjectKind;
import common.events.ThreatLevel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class ObjectView {

    @Id
    private String objectId;
    @Enumerated(EnumType.STRING)
    private ObjectKind kind;
    private String name;
    private Instant approachTime;
    private Double diameterMeters;
    private Double missDistanceKm;
    @Enumerated(EnumType.STRING)
    private ThreatLevel level;
    private String rule;
    private String reason;
    private Instant updatedAt;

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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
