package assessment.rules;

import common.events.ThreatLevel;

public record Verdict(ThreatLevel level, String rule, String reason) {
}
