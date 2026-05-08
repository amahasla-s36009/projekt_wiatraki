package src.data;

import src.models.*;

import java.util.ArrayList;
import java.util.List;

public class DaneStudenta {

    public static WindFarm utworzFarme() {
        WindTurbine t1 = new WindTurbine(
                "T001", "Siemens SWT-4.0-130",
                4000, 90,
                new String[]{"POWER", "TEMP", "WIND_SPEED"}
        );

        WindTurbine t2 = new WindTurbine(
                "T002", "Vestas V112",
                3000, 80,
                new String[]{"POWER", "TEMP", "RPM"}
        );

        WindTurbine t3 = new WindTurbine(
                "T003", "GE 2.5-120",
                2500, 85,
                new String[]{"POWER", "TEMP", "VIBRATION", "PRESSURE"}
        );

        List<WindTurbine> turbines = new ArrayList<>();
        turbines.add(t1);
        turbines.add(t2);
        turbines.add(t3);

        // логи
        List<LogEntry> logs = new ArrayList<>();

        String[] operators = {
                "Anna Kowalska",
                "Jan Nowak",
                "Piotr Zieliński"
        };

        // минимум 4 месяца
        String[] months = {"01", "02", "03", "04"};

        for (int i = 1; i <= 60; i++) {
            // выбор турбины
            WindTurbine t = turbines.get((i - 1) % turbines.size());

            String turbineId = t.getTurbineId();

            // дата
            String month = months[(i - 1) % months.length];
            String date = "2024-" + month + "-" + String.format("%02d", (i % 28) + 1);

            // время
            String time = String.format("%02d:%02d", i % 24, (i * 2) % 60);

            // тип события
            String type;
            if (i % 5 == 0) type = "ALARM"; // >=10
            else if (i % 9 == 0) type = "MAINTENANCE"; // >=5
            else if (i % 7 == 0) type = "SHUTDOWN";
            else if (i % 4 == 0) type = "STARTUP";
            else type = "OPERATIONAL";

            String operator = operators[i % operators.length]; // оператор

            String[] sensors = t.getSensors(); // сенсоры
            SensorReading[] readings = new SensorReading[sensors.length];

            for (int j = 0; j < sensors.length; j++) {

                String s = sensors[j];
                double value;

                switch (s) {
                    case "POWER":
                        value = 500 + i * 20 + (i % 7);
                        break;
                    case "TEMP":
                        value = 10 + (i % 15);
                        break;
                    case "WIND_SPEED":
                        value = 4 + (i % 12);
                        break;
                    case "RPM":
                        value = 900 + i * 3;
                        break;
                    case "VIBRATION":
                        value = (i % 5) * 0.2;
                        break;
                    case "PRESSURE":
                        value = 1 + (i % 3) * 0.5;
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown sensor: " + s);
                }

                readings[j] = new SensorReading(s, value);
            }

            logs.add(new LogEntry( // создание лога
                    turbineId,
                    date,
                    time,
                    type,
                    operator,
                    readings
            ));
        }
        return new WindFarm(
                "Bałtycka Farma Wiatrowa",
                "GreenWind Polska",
                "Polska – Bałtyk",
                turbines,
                logs
        );
    }
}
