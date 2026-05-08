package src.models;

import java.util.Arrays;

public class WindTurbine {
    private final String turbineId;
    private final String model; // модель турбины
    private final int ratedPowerKw; // номинальная мощность
    private final int hubHeightM; // высота башни
    private final String[] sensors; // какие сенсоры установлены

    public WindTurbine(String turbineId, String model, int ratedPowerKw, int hubHeightM, String[] sensors) {
        this.turbineId = turbineId;
        this.model = model;
        this.ratedPowerKw = ratedPowerKw;
        this.hubHeightM = hubHeightM;
        this.sensors = Arrays.copyOf(sensors, sensors.length);
    }

    public String getTurbineId() {
        return turbineId;
    }

    public String[] getSensors() { // чтобы внешний код не мог ничего поменять
        return Arrays.copyOf(sensors, sensors.length);
    }

    public boolean hasSensor(String name) {
        for (String s : sensors) {
            if (s.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %d kW | %d m | %d sensorów",
                turbineId, model, ratedPowerKw, hubHeightM, sensors.length);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof WindTurbine other)) return false;
        return turbineId.equals(other.turbineId);
    }
}