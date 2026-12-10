package obd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DtcDictionaryTest {

    DtcDictionary dictionary = new DtcDictionary();

    @Test
    public void testDescribeKnownCodes() {
        assertEquals("Coolant temperature below thermostat regulating temperature", dictionary.describe("P0128"));
        assertEquals("System too lean (bank 1)", dictionary.describe("P0171"));
        assertEquals("Random or multiple cylinder misfire detected", dictionary.describe("P0300"));
        assertEquals("Cylinder 1 misfire detected", dictionary.describe("P0301"));
        assertEquals("Cylinder 2 misfire detected", dictionary.describe("P0302"));
        assertEquals("Cylinder 3 misfire detected", dictionary.describe("P0303"));
        assertEquals("Cylinder 4 misfire detected", dictionary.describe("P0304"));
        assertEquals("Catalyst system efficiency below threshold (bank 1)", dictionary.describe("P0420"));
        assertEquals("Evaporative emission system small leak detected", dictionary.describe("P0442"));
        assertEquals("Evaporative emission system large leak detected", dictionary.describe("P0455"));
    }

    @Test
    public void testDescribeUnknownCode() {
        assertEquals("Unknown code", dictionary.describe("P9999"));
    }
}
