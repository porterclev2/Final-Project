package model;

public class Reading {
    public long time;
    public String sensor;
    public double value;

    public Reading(long time, String sensor, double value) {
        this.time = time;
        this.sensor = sensor;
        this.value = value;
    }

    @Override
    public String toString() {
        return time + " " + sensor + "=" + value;
    }
}
