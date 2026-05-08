package src.app;

import src.data.DaneStudenta;
import src.analysis.FarmAnalytics;
import src.models.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TurbineApp {

    private final WindFarm farm;
    private final FarmAnalytics analytics;
    private final Scanner sc = new Scanner(System.in);

    public TurbineApp() {
        this.farm = DaneStudenta.utworzFarme();
        this.analytics = new FarmAnalytics(farm);
    }

    public void run() {
        while (true) {
            menu();
            String choice = sc.nextLine();
            switch (choice) {
                case "1" -> showStats(); // он выводит всю аналитику по ферме в консоль
                case "2" -> turbineMenu(); // показывает все данные по одной выбранной турбине
                case "3" -> browseEvents(); // просмотр и анализ логов с фильтрацией
                case "4" -> addEntry();
                case "5" -> showInfo();
                case "0" -> {
                    System.out.println("Koniec.");
                    return;
                }
                default -> System.out.println("Błędna opcja!");
            }
        }
    }

    private void menu() {
        System.out.println("\n=== WIND FARM ===");
        System.out.println("1. Statystyki");
        System.out.println("2. Analiza turbiny");
        System.out.println("3. Przegląd zdarzeń");
        System.out.println("4. Dodaj wpis");
        System.out.println("5. Info");
        System.out.println("0. Wyjście");
        System.out.print(">> ");
    }

    // showStats() - мини-аналитическая панель, а не просто вывод
    private void showStats() {
        System.out.println("\n--- STATYSTYKI ---");

        System.out.println("Total POWER: " + analytics.getTotalPower()); // сумму всей энергии из всех логов

        System.out.println("\nEvent types:");
        analytics.countByEventType() // количество событий по типам
                .forEach((k, v) -> System.out.println(k + ": " + v)); // короткий цикл
        // (входные данные) -> действие -- Лямбда
        // Map в Java — это структура данных, которая хранит пары “ключ → значение”

        System.out.println("\nTop operator: " + analytics.topOperator()); // кто больше всего создавал записи
        System.out.println("Top turbine: " + analytics.topTurbineByPower()); // какая турбина дала больше всех мощности
        System.out.println("Top month: " + analytics.topMonth()); // какой месяц был самым сильным

        int[] hours = analytics.alarmPerHour(); // график ALARM по часам
        int max = 1;
        for (int h : hours) if (h > max) max = h; // ищет максимум

        System.out.println("\nALARM per hour:");
        for (int i = 0; i < 24; i++) {
            int bars = (int) ((hours[i] / (double) max) * 20); // переводит число в длину полоски
            System.out.printf("%02d: %s (%d)%n", i, "*".repeat(bars), hours[i]);
        }
    }

    // КАК РАБОТАЕТ turbineMenu():
    // Пользователь вводит Id, программа:
    // ищет турбину
    // выводит её
    // собирает логи только этой турбины
    // считает статистику
    // показывает с пагинацией
    private void turbineMenu() {
        System.out.print("ID turbiny: ");
        String id = sc.nextLine(); // ввод Id

        WindTurbine t = farm.getTurbineById(id); // поиск турбины
        if (t == null) {
            System.out.println("Nie ma takiej turbiny");
            return;
        }

        System.out.println(t); // вывод турбины

        List<LogEntry> logs = new ArrayList<>();
        for (LogEntry l : farm.getLogs()) { // фильтрация
            if (l.getTurbineId().equalsIgnoreCase(id)) { // оставляем только нужную турбину
                logs.add(l); // добавляем в результат
            }
        }

        System.out.println("Wpisy: " + logs.size()); // сколько всего записей у турбины

        long alarms = 0;
        for (LogEntry l : logs) {
            if (l.isAlarm()) {
                alarms++;
            }
        }
        System.out.println("ALARM: " + alarms);

        paginate(logs); // вывод по 20 записей
    }

    // КАК РАБОТАЕТ browseEvents():
    // пользователь выбирает фильтр
    //        ↓
    // создаётся отфильтрованная копия WindFarm
    //        ↓
    // берём логи
    //        ↓
    // пагинация
    //        ↓
    // считаем POWER вручную
    private void browseEvents() {
        System.out.println("1. Turbina");
        System.out.println("2. Typ");
        System.out.println("3. Operator");
        System.out.println("4. Data");
        System.out.print(">> ");

        String opt = sc.nextLine();
        WindFarm f = farm;

        switch (opt) {
            case "1" -> {
                System.out.print("ID: ");
                f = f.filterByTurbine(sc.nextLine());
            }
            case "2" -> {
                System.out.print("Typ: ");
                f = f.filterByEventType(sc.nextLine());
            }
            case "3" -> {
                System.out.print("Operator: ");
                f = f.filterByOperator(sc.nextLine());
            }
            case "4" -> {
                try {
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy"); // ожидаемая дата - в формате 21.04.2026

                    System.out.print("Od: ");
                    LocalDate from = LocalDate.parse(sc.nextLine(), fmt); // парсинг и превращение в LocalDate

                    System.out.print("Do: ");
                    LocalDate to = LocalDate.parse(sc.nextLine(), fmt); // та же херня

                    f = f.filterByDateRange(from, to);
                }
                catch (Exception e){
                    System.out.println("Zły format daty!");
                    return;
                }
                // Почему try-catch здесь обязателен?
                // пользователь вводит текст
                // формат может быть неверный
                // parse() бросает exception
            }
        }

        List<LogEntry> logs = f.getLogs(); // получение логов
        paginate(logs);

        double sum = 0;
        for (LogEntry l : logs) {
            double p = l.computePowerOutput(); // аналитика вручную
            if (p != -1) sum += p;
        }

        System.out.println("SUMA POWER: " + sum);
        System.out.println("ILOŚĆ: " + logs.size());
    }

    // КАК РАБОТАЕТ addEntry()
    // ввод ID
    // поиск турбины
    // ввод даты
    // ввод времени
    // ввод типа
    // ввод оператора
    // ввод сенсоров (с проверкой)
    // создание LogEntry
    // добавление в farm
    private void addEntry() {
        try {
            System.out.print("ID turbiny: ");
            String id = sc.nextLine();

            WindTurbine t = farm.getTurbineById(id); // поиск турбины
            if (t == null) {
                System.out.println("Nie istnieje!");
                return;
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");

            System.out.print("Data (DD.MM.RRRR): ");
            String date = LocalDate.parse(sc.nextLine(), fmt).toString(); // преобразует в другой формат

            System.out.print("Czas (HH:MM): ");
            String time = sc.nextLine();

            System.out.print("Typ: ");
            String type = sc.nextLine();

            System.out.print("Operator: ");
            String op = sc.nextLine();
            if (op.isBlank()) throw new RuntimeException(); // если оператора нет - ошибка

            String[] sensors = t.getSensors(); // получил список сенсеров
            SensorReading[] readings = new SensorReading[sensors.length]; // создание массив

            for (int i = 0; i < sensors.length; i++) { // ввод значений
                while (true) { // цикл с проверкой
                    try {
                        System.out.print(sensors[i] + ": ");
                        double v = Double.parseDouble(sc.nextLine());
                        readings[i] = new SensorReading(sensors[i], v);
                        break;
                    } catch (Exception e) {
                        System.out.println("Błędna liczba!");
                    }
                }
            }

            LogEntry entry = new LogEntry(id, date, time, type, op, readings); // создание полноценный объект записи

            farm.getLogs().add(entry); // добавление

            System.out.println("Dodano!");

        } catch (Exception e) {
            System.out.println("Błąd danych!");
        }
    }

    private void showInfo() {
        System.out.println("\n--- INFO ---");
        System.out.println("Turbiny: " + farm.turbineCount());
        System.out.println("Logi: " + farm.logCount());

        System.out.println("Operatorzy:");
        for (String s : farm.getUniqueOperators()) {
            System.out.println("- " + s);
        }

        System.out.println("Typy zdarzeń:");
        for (String s : farm.getUniqueEventTypes()) {
            System.out.println("- " + s);
        }
    }

    private void paginate(List<LogEntry> logs) { // показывает список логов по 20 штук за раз, чтобы не выводить всё сразу
        int page = 0;

        while (true) { // цикл будет крутиться, пока пользователь не выйдет
            int start = page * 20;
            int end = Math.min(start + 20, logs.size()); // чтобы не выйти за границы списка

            if (start >= logs.size()) break;

            for (int i = start; i < end; i++) {
                System.out.println(logs.get(i)); // вывод только нужного куска списка
            }

            System.out.println("[Enter=dalej | q=wyjście]");
            String in = sc.nextLine();

            if (in.equalsIgnoreCase("q")) break;
            page++;
        }
    }
}