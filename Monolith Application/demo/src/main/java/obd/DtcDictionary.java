package obd;

public class DtcDictionary {

    public String describe(String code) {
        switch (code) {
            case "P0128":
                return "Coolant temperature below thermostat regulating temperature";
            case "P0171":
                return "System too lean (bank 1)";
            case "P0300":
                return "Random or multiple cylinder misfire detected";
            case "P0301":
                return "Cylinder 1 misfire detected";
            case "P0302":
                return "Cylinder 2 misfire detected";
            case "P0303":
                return "Cylinder 3 misfire detected";
            case "P0304":
                return "Cylinder 4 misfire detected";
            case "P0420":
                return "Catalyst system efficiency below threshold (bank 1)";
            case "P0442":
                return "Evaporative emission system small leak detected";
            case "P0455":
                return "Evaporative emission system large leak detected";
            default:
                return "Unknown code";
        }
    }
}
