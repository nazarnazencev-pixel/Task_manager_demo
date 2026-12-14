package ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_demo;

import ru.vsu.cs.oop26.g42.nazencev_n_yu.task_manager_lib.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final TaskManager manager = new TaskManager();

    public static void main(String[] args) {

        Reminder reminder = new Reminder(manager, 1000, event -> {
            System.out.println("\n>>> НАПОМИНАНИЕ: [" + event.getId() + "] "
                    + event.getDescription()
                    + " | до " + Event.formatTime(event.getEndEvent()));
            System.out.print("Ваш выбор: ");
        });

        reminder.start();

        System.out.println("-+- МЕНЕДЖЕР ЗАДАЧ +-+");

        boolean running = true;

        while (running) {
            printMenu();

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        showAllTasks();
                        break;

                    case "2":
                        addTask();
                        break;

                    case "3":
                        editTask();
                        break;

                    case "4":
                        deleteTask();
                        break;

                    case "5":
                        showFiltered(1, "Предстоящие задачи");
                        break;

                    case "6":
                        showFiltered(2, "Активные задачи");
                        break;

                    case "7":
                        showFiltered(3, "Завершённые задачи");
                        break;

                    case "8":
                        showFiltered(4, "Повторяющиеся задачи");
                        break;

                    case "9":
                        showFiltered(5, "Задачи на сегодня");
                        break;

                    case "0":
                        running = false;
                        break;

                    default:
                        System.out.println("Неверная команда!");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        reminder.stop();
        System.out.println("Программа завершена.");
    }

    private static void printMenu() {
        System.out.println("\n-+-+-+- МЕНЮ +-+-+-+-");
        System.out.println("1. Показать все задачи");
        System.out.println("2. Добавить задачу");
        System.out.println("3. Изменить задачу");
        System.out.println("4. Удалить задачу");
        System.out.println("5. Предстоящие задачи");
        System.out.println("6. Активные задачи");
        System.out.println("7. Завершённые задачи");
        System.out.println("8. Повторяющиеся задачи");
        System.out.println("9. Задачи на сегодня");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private static void addTask() {
        System.out.println("\n-+- ДОБАВЛЕНИЕ ЗАДАЧИ +-+");

        System.out.print("Описание: ");
        String description = scanner.nextLine();

        LocalDateTime start = readDate("Время начала (dd.MM.yyyy HH:mm): ");
        LocalDateTime end = readDate("Время окончания (dd.MM.yyyy HH:mm): ");

        if (end.isBefore(start)) {
            System.out.println("Ошибка: окончание раньше начала!");
            return;
        }

        RepeatMode mode = readRepeatMode();

        Event event = manager.create(
                Event.toMillis(start),
                Event.toMillis(end),
                description,
                mode
        );

        System.out.println("Задача успешно добавлена!");
        System.out.println("ID задачи: " + event.getId());
    }

    private static void editTask() {
        System.out.println("\n-+- РЕДАКТИРОВАНИЕ ЗАДАЧИ +-+");

        int id = readInt("Введите ID задачи: ");

        Event event = manager.find(id);

        if (event == null) {
            System.out.println("Задача не найдена!");
            return;
        }

        System.out.println("Текущее описание: " + event.getDescription());

        System.out.print("Новое описание (Enter — без изменений): ");
        String description = scanner.nextLine();

        if (!description.isEmpty()) {
            event.setDescription(description);
        }

        System.out.print("Изменить время? (д/н): ");

        if (scanner.nextLine().equalsIgnoreCase("д")) {
            LocalDateTime start = readDate("Новое начало: ");
            LocalDateTime end = readDate("Новое окончание: ");

            if (end.isBefore(start)) {
                System.out.println("Ошибка: окончание раньше начала!");
                return;
            }

            event.setTimes(
                    Event.toMillis(start),
                    Event.toMillis(end)
            );
        }

        System.out.print("Изменить повторение? (д/н): ");

        if (scanner.nextLine().equalsIgnoreCase("д")) {
            event.setRepeatMode(readRepeatMode());
        }

        System.out.println("Задача обновлена!");
    }

    private static void deleteTask() {
        System.out.println("\n+-+ УДАЛЕНИЕ ЗАДАЧИ -+-");

        int id = readInt("Введите ID задачи: ");

        if (manager.remove(id)) {
            System.out.println("Задача удалена!");
        } else {
            System.out.println("Задача не найдена!");
        }
    }

    private static void showAllTasks() {
        System.out.println("\n+-+ ВСЕ ЗАДАЧИ -+-");
        showTasks(manager.getAllSorted());
    }

    private static void showFiltered(int code, String title) {
        System.out.println("\n--- " + title + " ---");

        showTasks(manager.filter(code, System.currentTimeMillis()));
    }

    private static void showTasks(Event[] events) {
        if (events.length == 0) {
            System.out.println("Список пуст.");
            return;
        }

        long now = System.currentTimeMillis();

        for (Event event : events) {
            System.out.println("-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-");

            System.out.println("ID: " + event.getId());
            System.out.println("Описание: " + event.getDescription());

            System.out.println("Начало: "
                    + Event.formatTime(event.getStartEvent()));

            System.out.println("Окончание: "
                    + Event.formatTime(event.getEndEvent()));

            System.out.println("Статус: "
                    + event.getStatus(now).getTitle());

            System.out.println("Повторение: "
                    + event.getRepeatMode().getTitle());
        }

        System.out.println("-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-");
    }

    private static RepeatMode readRepeatMode() {
        System.out.println("\nРежим повторения:");
        System.out.println("0. Без повторения");
        System.out.println("1. Каждую минуту");
        System.out.println("2. Каждый час");
        System.out.println("3. Каждый день");

        while (true) {
            int choice = readInt("Выберите режим: ");

            switch (choice) {
                case 0:
                    return RepeatMode.NONE;
                case 1:
                    return RepeatMode.MINUTELY;
                case 2:
                    return RepeatMode.HOURLY;
                case 3:
                    return RepeatMode.DAILY;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }

    private static LocalDateTime readDate(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return LocalDateTime.parse(input,
                        Event.FORMATTER
                );
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат! Пример: 15.12.2026 14:30");
            }
        }
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число!");
            }
        }
    }
}
