package model;

import java.util.ArrayList;
import java.util.List;

public class Session {
    public String name;
    public List<Reading> readings;

    public Session(String name) {
        this.name = name;
        this.readings = new ArrayList<>();
    }

    @Override
    public String toString() {
        return name + " (" + readings.size() + " readings)";
    }
}
