package watch;

import java.time.LocalDate;

public record PollRequest(LocalDate from, LocalDate to) {
}
