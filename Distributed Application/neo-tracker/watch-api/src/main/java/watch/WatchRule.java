package watch;

import common.events.ObjectKind;
import common.events.ThreatLevel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class WatchRule {

    @Id
    @GeneratedValue
    private Long id;
    private String owner;
    @Enumerated(EnumType.STRING)
    private ThreatLevel minLevel;
    @Enumerated(EnumType.STRING)
    private ObjectKind kind;
    private Double maxMissDistanceKm;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public ThreatLevel getMinLevel() {
        return minLevel;
    }

    public void setMinLevel(ThreatLevel minLevel) {
        this.minLevel = minLevel;
    }

    public ObjectKind getKind() {
        return kind;
    }

    public void setKind(ObjectKind kind) {
        this.kind = kind;
    }

    public Double getMaxMissDistanceKm() {
        return maxMissDistanceKm;
    }

    public void setMaxMissDistanceKm(Double maxMissDistanceKm) {
        this.maxMissDistanceKm = maxMissDistanceKm;
    }

    public boolean matches(ObjectView object) {
        if (!object.getLevel().isAtLeast(minLevel)) {
            return false;
        }
        if (kind != null && kind != object.getKind()) {
            return false;
        }
        return maxMissDistanceKm == null || (object.getMissDistanceKm() != null && object.getMissDistanceKm() <= maxMissDistanceKm);
    }
}
