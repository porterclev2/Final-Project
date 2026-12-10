package model;

public enum SensorType {
    SPEED("speed", "010D", "km/h") {
        @Override
        public double decode(String hex) {
            return hex.length() < 2 ? Double.NaN : Integer.parseInt(hex.substring(0, 2), 16);
        }
    },
    RPM("rpm", "010C", "rpm") {
        @Override
        public double decode(String hex) {
            return hex.length() < 4 ? Double.NaN : Integer.parseInt(hex.substring(0, 4), 16) / 4.0;
        }
    },
    COOLANT_TEMP("coolant", "0105", "C") {
        @Override
        public double decode(String hex) {
            return hex.length() < 2 ? Double.NaN : Integer.parseInt(hex.substring(0, 2), 16) - 40;
        }
    },
    THROTTLE("throttle", "0111", "%") {
        @Override
        public double decode(String hex) {
            return hex.length() < 2 ? Double.NaN : Integer.parseInt(hex.substring(0, 2), 16) * 100.0 / 255;
        }
    },
    FUEL_LEVEL("fuel", "012F", "%") {
        @Override
        public double decode(String hex) {
            return hex.length() < 2 ? Double.NaN : Integer.parseInt(hex.substring(0, 2), 16) * 100.0 / 255;
        }
    };

    private final String label;
    private final String pid;
    private final String unit;

    SensorType(String label, String pid, String unit) {
        this.label = label;
        this.pid = pid;
        this.unit = unit;
    }

    public String label() {
        return label;
    }

    public String pid() {
        return pid;
    }

    public String unit() {
        return unit;
    }

    public abstract double decode(String hex);
}
