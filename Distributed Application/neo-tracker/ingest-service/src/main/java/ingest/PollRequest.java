package ingest;

import java.time.LocalDate;

public record PollRequest(LocalDate from, LocalDate to) {
}
