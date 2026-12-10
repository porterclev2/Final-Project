package obd;

public class SimulatedObdConnection implements ObdConnection {

    @Override
    public String send(String command) {
        double t = System.currentTimeMillis() / 1000.0;
        switch (command) {
            case "ATZ":
                return "ELM327 v1.5";
            case "ATE0":
            case "ATSP0":
                return "OK";
            case "010D":
                return String.format("41 0D %02X", Math.round(60 + 20 * Math.sin(t / 10)));
            case "010C":
                long rpm = Math.round(2000 + 600 * Math.sin(t / 10)) * 4;
                return String.format("41 0C %02X %02X", rpm >> 8, rpm & 0xFF);
            case "0105":
                return String.format("41 05 %02X", 90 + 40);
            case "0111":
                return String.format("41 11 %02X", Math.round((20 + 10 * Math.sin(t / 5)) * 255 / 100));
            case "012F":
                return String.format("41 2F %02X", Math.round(62 * 255 / 100.0));
            case "03":
                return "43 03 01 04 20 00 00";
            default:
                return "?";
        }
    }

    @Override
    public void close() {
    }
}
