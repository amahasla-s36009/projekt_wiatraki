package src.models;

import java.util.Arrays;

public class LogEntry {
    private final String turbineId;
    private final String date;
    private final String time;
    private final String eventType; // тип собития
    private final String operator; // кто записал
    private final SensorReading[] readings; // показания события

    private static final String[] ALLOWED = {
            "OPERATIONAL", "ALARM", "MAINTENANCE", "SHUTDOWN", "STARTUP"
    };

    public LogEntry(String turbineId, String date, String time, String eventType, String operator, SensorReading[] readings) {
        boolean ok = false;
        for (String s : ALLOWED) {
            if (s.equals(eventType))
                ok = true;
        }
        if (!ok)
            throw new IllegalArgumentException("Invalid event type");

        this.turbineId = turbineId;
        this.date = date;
        this.time = time;
        this.eventType = eventType;
        this.operator = operator;
        this.readings = Arrays.copyOf(readings, readings.length);
    }

    public SensorReading[] getReadings() { // защитная копия
        return Arrays.copyOf(readings, readings.length); // массив сенсоров
    }

    public String getEventType() {
        return eventType;
    }

    public String getOperator() {
        return operator;
    }

    public String getTurbineId() {
        return turbineId;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public SensorReading getReadingByName(String name) {
        for (SensorReading r : readings) {
            if (r.getName().equalsIgnoreCase(name)) {
                return r;
            }
        }
        return null;
    }

    public double computePowerOutput() { // ищет сенсор power
        SensorReading r = getReadingByName("POWER");
        return r != null ? r.getValue() : -1.0; // не бросать exception
    }

    public boolean isAlarm() { // проверка
        return eventType.equals("ALARM");
    }

    @Override
    public String toString() {
        return String.format("[%s %s] %s | %s | %s | %d odczytów",
                date, time, turbineId, eventType, operator, readings.length);
    }
}
