package storage;

import model.Session;

public record ImportResult(Session session, int skippedRows) {
}
