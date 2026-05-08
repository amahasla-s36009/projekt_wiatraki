package src.analysis;

import src.models.*;
import java.util.*;

public class FarmAnalytics {

    private final WindFarm farm;

    public FarmAnalytics(WindFarm farm) {
        this.farm = farm;
    }

    public double getTotalPower() { // суммирует всю мощность
        double sum = 0;

        for (LogEntry l : farm.getLogs()) {
            double p = l.computePowerOutput();
            if (p != -1.0) {
                sum += p;
            }
        }
        return sum;
    }

    public Map<String, Integer> countByEventType() { // считает сколько событий каждого типа
        Map<String, Integer> map = new HashMap<>();

        for (LogEntry l : farm.getLogs()) { // получение типа события
            String type = l.getEventType();
            map.put(type, map.getOrDefault(type, 0) + 1);
            // если ключ есть возвращает значение
            // если нет возвращает значение по умолчанию (0)
        }
        return sortDesc(map);
    }

    public Map<String, Integer> alarmsPerTurbine() { // сколько аварий на каждую турбину
        Map<String, Integer> map = new HashMap<>();

        for (LogEntry l : farm.getLogs()) {
            if (l.isAlarm()) {
                String id = l.getTurbineId();
                map.put(id, map.getOrDefault(id, 0) + 1);
            }
        }
        return sortDesc(map);
    }

    public Map<String, Double> powerPerTurbine() { // сколько мощности дала каждая турбина
        Map<String, Double> map = new HashMap<>();

        for (LogEntry l : farm.getLogs()) {
            double p = l.computePowerOutput();
            if (p != -1.0) { // это сигнал, что нет сенсора POWER
                String id = l.getTurbineId();
                map.put(id, map.getOrDefault(id, 0.0) + p);
            }
        }
        return map;
    }

    public Map<String, Double> monthlyPower() { // мощность по месяцам (YYYY-MM)
        Map<String, Double> map = new TreeMap<>();

        for (LogEntry l : farm.getLogs()) {
            double p = l.computePowerOutput();
            if (p == -1.0) continue;

            String date = l.getDate(); // YYYY-MM-DD
            String month = date.substring(0, 7); // YYYY-MM

            map.put(month, map.getOrDefault(month, 0.0) + p);
        }
        return map;
    }

    public int[] alarmPerHour() { // массив 24 часа
        int[] hours = new int[24];

        for (LogEntry l : farm.getLogs()) {
            if (l.isAlarm()) {
                String time = l.getTime(); // HH:MM
                int hour = Integer.parseInt(time.substring(0, 2));
                hours[hour]++;
            }
        }
        return hours;
    }

    public String topOperator() { // кто больше всего писал логов
        Map<String, Integer> map = new HashMap<>();

        for (LogEntry l : farm.getLogs()) {
            String op = l.getOperator();
            map.put(op, map.getOrDefault(op, 0) + 1);
        }
        return maxKey(map);
    }

    public String topTurbineByPower() { // самая продуктивная турбина
        Map<String, Double> map = powerPerTurbine();
        return maxKey(map);
    }

    public String topMonth() { // самый продуктивный месяц
        Map<String, Double> map = monthlyPower();
        return maxKey(map);
    }

    // <K> - дженерик (любой тип ключа)
    //
    // Map<K, ? extends Number> - значение может быть:
    // Integer / Double / Float
    private <K> K maxKey(Map<K, ? extends Number> map) { // находит ключ с максимальным значением
        K bestKey = null;
        double max = Double.NEGATIVE_INFINITY; // если числа отрицательные

        for (Map.Entry<K, ? extends Number> e : map.entrySet()) { // перебирание пар
            double val = e.getValue().doubleValue();
            if (val > max) {
                max = val;
                bestKey = e.getKey();
            }
        }
        return bestKey;
    }

    private <K> Map<K, Integer> sortDesc(Map<K, Integer> map) { // сортирует Map по значениям (по убыванию)
        List<Map.Entry<K, Integer>> list = new ArrayList<>(map.entrySet());  // получится список пар

        list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        // Что происходит в Map<K, Integer> result = new LinkedHashMap<>();
        // сортировка списка
        // потом добавление элементов в Map
        // LinkedHashMap сохраняет этот порядок
        Map<K, Integer> result = new LinkedHashMap<>(); // сохраняет порядок вставки (после сортировки)
        for (Map.Entry<K, Integer> e : list) {
            result.put(e.getKey(), e.getValue()); // кладём уже в отсортированном порядке
        }
        return result;
    }
}
