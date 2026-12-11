package assessment.rules;

public class ThreatRules {

    public static ThreatRule standardChain() {
        ThreatRule head = new FireballEnergyRule();
        head.then(new ImpactCorridorRule()).then(new HazardousAsteroidRule()).then(new CloseApproachRule())
                .then(new DistantObjectRule()).then(new DefaultRule());
        return head;
    }
}
