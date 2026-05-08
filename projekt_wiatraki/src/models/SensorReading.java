package src.models;

public final class SensorReading {
    private final String name;
    private final double value;

    public SensorReading(String name, double value) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Sensor name cannot be null or empty");
        }
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.format("%s: %.3f", name, value);
    } // 3 знака после запятой

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SensorReading)) return false;
        SensorReading other = (SensorReading) o;
        return name.equals(other.name) && // == did not work 0-0
                Math.abs(value - other.value) < 1e-9; // сравнение double с точностью
    }

    @Override
    public int hashCode() { // would have problems without it
        return 31 * name.hashCode() + Double.hashCode(value);
    }

}
