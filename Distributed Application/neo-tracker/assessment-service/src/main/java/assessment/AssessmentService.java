package assessment;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import assessment.rules.ThreatRule;
import assessment.rules.ThreatRules;
import assessment.rules.Verdict;
import common.events.ObjectDetected;
import common.messaging.EventPublisher;
import common.messaging.Routing;

@Service
public class AssessmentService {

    private final ThreatRule rules;
    private final AssessmentRepository repository;
    private final EventPublisher publisher;

    @Autowired
    public AssessmentService(AssessmentRepository repository, EventPublisher publisher) {
        this(ThreatRules.standardChain(), repository, publisher);
    }

    public AssessmentService(ThreatRule rules, AssessmentRepository repository, EventPublisher publisher) {
        this.rules = rules;
        this.repository = repository;
        this.publisher = publisher;
    }

    public Assessment assess(ObjectDetected event) {
        Verdict verdict = rules.evaluate(event);
        Assessment assessment = new Assessment();
        assessment.setObjectId(event.objectId());
        assessment.setKind(event.kind());
        assessment.setName(event.name());
        assessment.setApproachTime(event.approachTime());
        assessment.setDiameterMeters(event.diameterMeters());
        assessment.setMissDistanceKm(event.missDistanceKm());
        assessment.setVelocityKps(event.velocityKps());
        assessment.setHazardous(event.hazardous());
        assessment.setImpactEnergyKt(event.impactEnergyKt());
        assessment.setLevel(verdict.level());
        assessment.setRule(verdict.rule());
        assessment.setReason(verdict.reason());
        assessment.setAssessedAt(Instant.now());
        repository.save(assessment);
        publisher.publish(Routing.OBJECT_ASSESSED, assessment.toEvent());
        return assessment;
    }
}
