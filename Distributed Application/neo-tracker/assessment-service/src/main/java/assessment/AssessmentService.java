package assessment;

import java.time.Instant;

import org.springframework.stereotype.Service;

import common.events.ObjectDetected;
import common.events.ObjectKind;
import common.events.ThreatLevel;
import common.messaging.EventPublisher;
import common.messaging.Routing;

@Service
public class AssessmentService {

    private final AssessmentRepository repository;
    private final EventPublisher publisher;

    public AssessmentService(AssessmentRepository repository, EventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public Assessment assess(ObjectDetected event) {
        ThreatLevel level;
        String rule;
        String reason;
        Double miss = event.missDistanceKm();
        Double diameter = event.diameterMeters();
        if (event.kind() == ObjectKind.FIREBALL) {
            rule = "FireballEnergyRule";
            Double energy = event.impactEnergyKt();
            if (energy != null && energy >= 1.0) {
                level = ThreatLevel.ELEVATED;
                reason = "Impact energy of " + energy + " kt is at least 1 kt";
            } else {
                level = ThreatLevel.LOW;
                reason = energy == null ? "No impact energy was reported" : "Impact energy of " + energy + " kt is below 1 kt";
            }
        } else if (miss != null && miss < 384400 && diameter != null && diameter >= 50) {
            level = ThreatLevel.HIGH;
            rule = "ImpactCorridorRule";
            reason = "Passes " + Math.round(miss) + " km away, inside 1 lunar distance, and is " + Math.round(diameter) + " m wide";
        } else if (event.hazardous()) {
            level = ThreatLevel.ELEVATED;
            rule = "HazardousAsteroidRule";
            reason = "NASA flags it as a potentially hazardous asteroid";
        } else if (miss != null && miss < 1922000) {
            level = ThreatLevel.ELEVATED;
            rule = "CloseApproachRule";
            reason = "Passes " + Math.round(miss) + " km away, inside 5 lunar distances";
        } else if (miss != null && miss > 7479894) {
            level = ThreatLevel.NONE;
            rule = "DistantObjectRule";
            reason = "Passes " + Math.round(miss) + " km away, farther than 0.05 AU";
        } else {
            level = ThreatLevel.LOW;
            rule = "DefaultRule";
            reason = "No other rule applies";
        }

        Assessment assessment = new Assessment();
        assessment.setObjectId(event.objectId());
        assessment.setKind(event.kind());
        assessment.setName(event.name());
        assessment.setApproachTime(event.approachTime());
        assessment.setDiameterMeters(diameter);
        assessment.setMissDistanceKm(miss);
        assessment.setVelocityKps(event.velocityKps());
        assessment.setHazardous(event.hazardous());
        assessment.setImpactEnergyKt(event.impactEnergyKt());
        assessment.setLevel(level);
        assessment.setRule(rule);
        assessment.setReason(reason);
        assessment.setAssessedAt(Instant.now());
        repository.save(assessment);
        publisher.publish(Routing.OBJECT_ASSESSED, assessment.toEvent());
        return assessment;
    }
}
