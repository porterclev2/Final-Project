package model;

public enum SensorType {
    SPEED("010D", "km/h") {
        @Override
        public double decode(int a, int b) {
            return a;
        }
    },
    RPM("010C", "rpm") {
        @Override
        public double decode(int a, int b) {
            return (a * 256 + b) / 4.0;
        }
    },
    COOLANT_TEMP("0105", "C") {
        @Override
        public double decode(int a, int b) {
            return a - 40;
        }
    },
    THROTTLE("0111", "%") {
        @Override
        public double decode(int a, int b) {
            return a * 100.0 / 255;
        }
    },
    FUEL_LEVEL("012F", "%") {
        @Override
        public double decode(int a, int b) {
            return a * 100.0 / 255;
        }
    };

    private final String pid;
    private final String unit;

    SensorType(String pid, String unit) {
        this.pid = pid;
        this.unit = unit;
    }

    public String pid() {
        return pid;
    }

    public String unit() {
        return unit;
    }

    public abstract double decode(int a, int b);
}
