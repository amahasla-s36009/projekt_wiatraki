package src.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class WindFarm {
    private final String name;
    private final String operator;
    private final String location;

    private final List<WindTurbine> turbines;
    private final List<LogEntry> logs;

    public WindFarm(String name, String operator, String location,
                    List<WindTurbine> turbines,
                    List<LogEntry> logs) {
        this.name = name;
        this.operator = operator;
        this.location = location;
        this.turbines = turbines;
        this.logs = logs;
    }

    public int logCount() {  // геттер
        return logs.size();
    }

    public int turbineCount() { // геттер
        return turbines.size();
    }

    public List<LogEntry> getLogs() {
        return new ArrayList<>(logs);
    }

    public WindTurbine getTurbineById(String id) { // поиск турбины по id
        for (WindTurbine t : turbines) {
            if (t.getTurbineId().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return null;
    }

    public String[] getUniqueTurbineIds() { // возвращает массив id всех турбин
        ArrayList<String> result = new ArrayList<>(); // не массив, потому что размер заранее неизвестен
        for (WindTurbine t : turbines) { // перебирание всех турбин
            result.add(t.getTurbineId()); // добавление их в список
        }
        return result.toArray(new String[0]); // само подгонится под размер
    }

    private boolean containsIgnoreCase(ArrayList<String> list, String value) { // проверка уникальности
        for (String s : list) {
            if (s.equalsIgnoreCase(value)) return true;
        }
        return false;
    }

    public String[] getUniqueOperators() { // возвращает уникальный список операторов (без повторений)
        ArrayList<String> result = new ArrayList<>();
        for (LogEntry l : logs) { // перебирание каждого LogEntry
            String op = l.getOperator(); // получение оператора
            if (!containsIgnoreCase(result, op)) { // проверка, есть ли уже такой оператор в списке
                result.add(op);
            }
        }
        return result.toArray(new String[0]);
    }

    public String[] getUniqueEventTypes() { // всё то же самое, только с EventTypes
        ArrayList<String> result = new ArrayList<>();
        for (LogEntry l : logs) {
            String type = l.getEventType();
            if (!containsIgnoreCase(result, type)) {
                result.add(type);
            }
        }
        return result.toArray(new String[0]);
    }

    public WindFarm filterByTurbine(String turbineId) { // возвращает новый WindFarm, в которой есть только логи для определённой турбины
        ArrayList<LogEntry> filtered = new ArrayList<>();
        for (LogEntry l : logs) {
            if (l.getTurbineId().equalsIgnoreCase(turbineId)) { // если Id совпадает (без учёта первого регистра)
                filtered.add(l);
            }
        }
        return new WindFarm(name, operator, location, turbines, filtered); // создание нового объекта
    }

    public WindFarm filterByEventType(String type) { // такая же херня
        ArrayList<LogEntry> filtered = new ArrayList<>();
        for (LogEntry l : logs) {
            if (l.getEventType().equalsIgnoreCase(type)) {
                filtered.add(l);
            }
        }
        return new WindFarm(name, operator, location, turbines, filtered);
    }

    public WindFarm filterByOperator(String operatorName) { // и тут тоже
        ArrayList<LogEntry> filtered = new ArrayList<>();
        for (LogEntry l : logs) {
            if (l.getOperator().equalsIgnoreCase(operatorName)) {
                filtered.add(l);
            }
        }
        return new WindFarm(name, operator, location, turbines, filtered);
    }

    // Метод filterByDateRange преобразует дату из строки в LocalDate, затем проверяет, находится ли она в диапазоне от "from"
    // до "to" включительно, и возвращает новый объект WindFarm с отфильтрованными логами.

    public WindFarm filterByDateRange(LocalDate from, LocalDate to) { // возвращает новую ферму, где есть записи только с определённого диапазона
        ArrayList<LogEntry> filtered = new ArrayList<>();
        for (LogEntry l : logs) {
            LocalDate d = LocalDate.parse(l.getDate()); // LocalDate.parse() превращает строку в объект даты
            if ((d.isEqual(from) || d.isAfter(from)) && (d.isEqual(to) || d.isBefore(to))) { // проверка диапазона
                filtered.add(l);
            }
        }
        return new WindFarm(name, operator, location, turbines, filtered);
    }
}
