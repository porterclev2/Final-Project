package assessment;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AssessmentService {

    private final AssessmentRepository repository;
    private final RestTemplate rest;
    private final String taskingUrl;
    private final String watchUrl;

    public AssessmentService(AssessmentRepository repository, RestTemplateBuilder builder,
            @Value("${assessment.tasking-url}") String taskingUrl, @Value("${assessment.watch-url}") String watchUrl) {
        this.repository = repository;
        this.rest = builder.build();
        this.taskingUrl = taskingUrl;
        this.watchUrl = watchUrl;
    }

    public Assessment assess(DetectedObjectDto dto) {
        String level;
        String rule;
        String reason;
        Double miss = dto.missDistanceKm();
        Double diameter = dto.diameterMeters();
        if ("FIREBALL".equals(dto.kind())) {
            rule = "FireballEnergyRule";
            Double energy = dto.impactEnergyKt();
            if (energy != null && energy >= 1.0) {
                level = "ELEVATED";
                reason = "Impact energy of " + energy + " kt is at least 1 kt";
            } else {
                level = "LOW";
                reason = energy == null ? "No impact energy was reported" : "Impact energy of " + energy + " kt is below 1 kt";
            }
        } else if (miss != null && miss < 384400 && diameter != null && diameter >= 50) {
            level = "HIGH";
            rule = "ImpactCorridorRule";
            reason = "Passes " + Math.round(miss) + " km away, inside 1 lunar distance, and is " + Math.round(diameter) + " m wide";
        } else if (dto.hazardous()) {
            level = "ELEVATED";
            rule = "HazardousAsteroidRule";
            reason = "NASA flags it as a potentially hazardous asteroid";
        } else if (miss != null && miss < 1922000) {
            level = "ELEVATED";
            rule = "CloseApproachRule";
            reason = "Passes " + Math.round(miss) + " km away, inside 5 lunar distances";
        } else if (miss != null && miss > 7479894) {
            level = "NONE";
            rule = "DistantObjectRule";
            reason = "Passes " + Math.round(miss) + " km away, farther than 0.05 AU";
        } else {
            level = "LOW";
            rule = "DefaultRule";
            reason = "No other rule applies";
        }

        Assessment assessment = new Assessment();
        assessment.setObjectId(dto.objectId());
        assessment.setKind(dto.kind());
        assessment.setName(dto.name());
        assessment.setApproachTime(dto.approachTime());
        assessment.setDiameterMeters(diameter);
        assessment.setMissDistanceKm(miss);
        assessment.setVelocityKps(dto.velocityKps());
        assessment.setHazardous(dto.hazardous());
        assessment.setImpactEnergyKt(dto.impactEnergyKt());
        assessment.setLevel(level);
        assessment.setRule(rule);
        assessment.setReason(reason);
        assessment.setAssessedAt(Instant.now());
        repository.save(assessment);

        AssessmentDto result = new AssessmentDto(dto.objectId(), dto.kind(), dto.name(), dto.approachTime(), diameter, miss,
                level, rule, reason);
        rest.postForEntity(taskingUrl + "/assessments", result, Void.class);
        rest.postForEntity(watchUrl + "/internal/assessments", result, Void.class);
        return assessment;
    }
}
