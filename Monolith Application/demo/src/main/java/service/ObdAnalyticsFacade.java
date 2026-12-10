package service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import analysis.TripSummary;
import model.Reading;
import model.SensorType;
import model.Session;
import model.TroubleCode;
import monitor.LiveMonitor;
import monitor.ReadingListener;
import monitor.SessionRecorder;
import obd.ConnectionFactory;
import obd.DtcDictionary;
import obd.Elm327Adapter;
import obd.ObdConnection;
import obd.VehicleDataSource;
import storage.CsvSessionFile;
import storage.ImportResult;
import storage.SessionRepository;

public class ObdAnalyticsFacade {
    private ObdConnection connection;
    private VehicleDataSource source;
    private LiveMonitor monitor;
    private SessionRecorder recorder;
    private final SessionRepository repository = SessionRepository.getInstance();
    private final TripSummary tripSummary = new TripSummary();
    private final DtcDictionary dtcDictionary = new DtcDictionary();

    public List<String> scanDevices() {
        return ConnectionFactory.scanDevices();
    }

    public synchronized void connect(String device) {
        disconnect();
        connection = ConnectionFactory.create(device);
        VehicleDataSource adapter = new Elm327Adapter(connection);
        adapter.initialize();
        source = adapter;
        monitor = new LiveMonitor(adapter);
        monitor.start();
    }

    public synchronized void disconnect() {
        if (monitor != null) {
            monitor.stop();
        }
        ObdConnection current = connection;
        connection = null;
        source = null;
        monitor = null;
        if (current != null) {
            current.close();
        }
    }

    public synchronized boolean isConnected() {
        return source != null;
    }

    public synchronized void addListener(ReadingListener listener) {
        if (monitor == null) {
            throw new IllegalStateException("Not connected. Choose Connect first");
        }
        monitor.addListener(listener);
    }

    public synchronized void removeListener(ReadingListener listener) {
        if (monitor != null) {
            monitor.removeListener(listener);
        }
    }

    public synchronized String startRecording() {
        if (monitor == null) {
            throw new IllegalStateException("Not connected. Choose Connect first");
        }
        if (recorder != null && recorder.isRecording()) {
            throw new IllegalStateException("Already recording");
        }
        Session session = new Session(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")),
                Instant.now());
        recorder = new SessionRecorder(session, repository);
        monitor.addListener(recorder);
        return session.getName();
    }

    public synchronized int stopRecording() {
        SessionRecorder current = recorder;
        if (current == null || !current.isRecording()) {
            throw new IllegalStateException("Not recording");
        }
        if (monitor != null) {
            monitor.removeListener(current);
        }
        recorder = null;
        return current.stop();
    }

    public ImportResult importCsv(Path file) throws IOException {
        ImportResult result = CsvSessionFile.read(file);
        repository.save(result.session());
        return result;
    }

    public List<Session> listSessions() {
        return repository.findAll();
    }

    public List<Reading> readingsFor(Session session, SensorType sensor) {
        return session.readingsFor(sensor);
    }

    public Map<String, OptionalDouble> summarize(Session session) {
        return tripSummary.calculate(session);
    }

    public synchronized List<TroubleCode> readTroubleCodes() {
        if (source == null) {
            throw new IllegalStateException("Not connected. Choose Connect first");
        }
        List<TroubleCode> codes = new ArrayList<>();
        for (String code : source.readTroubleCodes()) {
            codes.add(new TroubleCode(code, dtcDictionary.describe(code)));
        }
        return codes;
    }
}
