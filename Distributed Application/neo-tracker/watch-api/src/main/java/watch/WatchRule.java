package watch;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class WatchRule {

    @Id
    @GeneratedValue
    private Long id;
    private String owner;
    private String minLevel;
    private String kind;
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

    public String getMinLevel() {
        return minLevel;
    }

    public void setMinLevel(String minLevel) {
        this.minLevel = minLevel;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public Double getMaxMissDistanceKm() {
        return maxMissDistanceKm;
    }

    public void setMaxMissDistanceKm(Double maxMissDistanceKm) {
        this.maxMissDistanceKm = maxMissDistanceKm;
    }
}
