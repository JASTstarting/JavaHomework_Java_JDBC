package javahomework.java.jdbc;

import java.sql.*;

public class Main {

    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
    private static final String USER = "SYSTEM_ADMINISTRATOR";
    private static final String PASSWORD = "2307Kata";

    public static void main(String[] args) {
        try {
            showMenu();
        } catch (SQLException e) {
            System.err.println("❌ Ошибка базы данных: " + e.getMessage());
        }
    }

    private static void showMenu() throws SQLException {
        while (true) {
            System.out.println("\n=== МЕНЮ ===");
            System.out.println("1. Показать все автомобили");
            System.out.println("2. Показать всех производителей");
            System.out.println("3. Количество авто по производителям");
            System.out.println("4. Производитель с наибольшим кол-вом авто");
            System.out.println("5. Производитель с наименьшим кол-вом авто");
            System.out.println("6. Автомобили по году выпуска");
            System.out.println("7. Автомобили по диапазону годов");
            System.out.println("8. Автомобили по производителю");
            System.out.println("9. Фильтр по цвету");
            System.out.println("10. Фильтр по объёму двигателя");
            System.out.println("11. Фильтр по типу кузова");
            System.out.println("12. Добавить автомобиль");
            System.out.println("13. Удалить автомобиль (по ID)");
            System.out.println("14. Обновить автомобиль (по ID)");
            System.out.println("0. Выход");

            String choice = IO.readln("Выберите пункт: ");

            if (choice.equals("0")) break;

            switch (choice) {
                case "1" -> showAllCars();
                case "2" -> showManufacturers();
                case "3" -> showManufacturerCounts();
                case "4" -> showMaxManufacturer();
                case "5" -> showMinManufacturer();
                case "6" -> showCarsByYear();
                case "7" -> showCarsByYearRange();
                case "8" -> showCarsByManufacturer();
                case "9" -> filterByColor();
                case "10" -> filterByEngine();
                case "11" -> filterByType();
                case "12" -> addCar();
                case "13" -> deleteCar();
                case "14" -> updateCar();
                default -> System.out.println("❌ Неверный номер пункта");
            }
        }
    }

    // ЗАДАНИЕ 2
    private static void showAllCars() throws SQLException {
        String sql = "SELECT * FROM Cars ORDER BY ID";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n🚗 Все автомобили:");
            printCars(resultSet);
        }
    }

    private static void showManufacturers() throws SQLException {
        String sql = "SELECT DISTINCT MANUFACTURER FROM Cars ORDER BY MANUFACTURER";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n🏭 Производители:");
            while (resultSet.next()) {
                System.out.println("- " + resultSet.getString("MANUFACTURER"));
            }
        }
    }

    private static void showManufacturerCounts() throws SQLException {
        String sql = "SELECT MANUFACTURER, COUNT(*) AS TOTAL FROM Cars GROUP BY MANUFACTURER ORDER BY MANUFACTURER";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n📊 Авто по производителям:");
            while (resultSet.next()) {
                System.out.println(resultSet.getString("MANUFACTURER") + ": " + resultSet.getInt("TOTAL"));
            }
        }
    }

    // ЗАДАНИЕ 3
    private static void showMaxManufacturer() throws SQLException {
        String sql = "SELECT MANUFACTURER, COUNT(*) AS CNT FROM Cars GROUP BY MANUFACTURER ORDER BY CNT DESC FETCH FIRST 1 ROWS ONLY";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n🏆 Максимальный производитель:");
            if (resultSet.next()) {
                System.out.println(resultSet.getString("MANUFACTURER") + " (" + resultSet.getInt("CNT") + " авто)");
            }
        }
    }

    private static void showMinManufacturer() throws SQLException {
        String sql = "SELECT MANUFACTURER, COUNT(*) AS CNT FROM Cars GROUP BY MANUFACTURER ORDER BY CNT ASC FETCH FIRST 1 ROWS ONLY";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("\n📉 Минимальный производитель:");
            if (resultSet.next()) {
                System.out.println(resultSet.getString("MANUFACTURER") + " (" + resultSet.getInt("CNT") + " авто)");
            }
        }
    }

    private static void showCarsByYear() throws SQLException {
        int year = IO.readInt("\nВведите год выпуска: ");
        String sql = "SELECT * FROM Cars WHERE YEAR = ? ORDER BY ID";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, year);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n📅 Автомобили " + year + " года:");
                printCars(resultSet);
            }
        }
    }

    private static void showCarsByYearRange() throws SQLException {
        int start = IO.readInt("\nНачальный год: ");
        int end = IO.readInt("Конечный год: ");
        String sql = "SELECT * FROM Cars WHERE YEAR BETWEEN ? AND ? ORDER BY YEAR";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, start);
            preparedStatement.setInt(2, end);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n📅 Автомобили за " + start + "-" + end + " гг.:");
                printCars(resultSet);
            }
        }
    }

    // ЗАДАНИЕ 4
    private static void showCarsByManufacturer() throws SQLException {
        String manufacturer = IO.readln("\nВведите производителя: ");
        String sql = "SELECT * FROM Cars WHERE UPPER(MANUFACTURER) = UPPER(?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, manufacturer);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n🏭 Автомобили " + manufacturer + ":");
                printCars(resultSet);
            }
        }
    }

    private static void filterByColor() throws SQLException {
        String color = IO.readln("\nВведите цвет: ");
        String sql = "SELECT * FROM Cars WHERE UPPER(COLOR) = UPPER(?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, color);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n🎨 Автомобили цвета " + color + ":");
                printCars(resultSet);
            }
        }
    }

    private static void filterByEngine() throws SQLException {
        double volume = IO.readDouble("\nВведите объём двигателя: ");
        String sql = "SELECT * FROM Cars WHERE ENGINE_VOLUME = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setDouble(1, volume);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n⚙️ Автомобили с объёмом " + volume + ":");
                printCars(resultSet);
            }
        }
    }

    private static void filterByType() throws SQLException {
        String type = IO.readln("\nВведите тип кузова (sedan/hatchback/wagon): ");
        String sql = "SELECT * FROM Cars WHERE UPPER(CAR_TYPE) = UPPER(?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, type);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("\n🚙 Автомобили типа " + type + ":");
                printCars(resultSet);
            }
        }
    }

    // ЗАДАНИЕ 5
    private static void addCar() throws SQLException {
        System.out.println("\n➕ Добавление автомобиля:");
        String manufacturer = IO.readln("Производитель: ");
        String model = IO.readln("Модель: ");
        double engineVolume = IO.readDouble("Объём двигателя: ");
        int year = IO.readInt("Год выпуска: ");
        String color = IO.readln("Цвет: ");
        String carType = IO.readln("Тип кузова: ");

        String sql = "INSERT INTO Cars (MANUFACTURER, MODEL, ENGINE_VOLUME, YEAR, COLOR, CAR_TYPE) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, manufacturer);
            preparedStatement.setString(2, model);
            preparedStatement.setDouble(3, engineVolume);
            preparedStatement.setInt(4, year);
            preparedStatement.setString(5, color);
            preparedStatement.setString(6, carType);

            preparedStatement.execute(); // как в примере преподавателя
            System.out.println("✅ Автомобиль добавлен!");
        }
    }

    private static void deleteCar() throws SQLException {
        int id = IO.readInt("\nВведите ID автомобиля для удаления: ");
        String sql = "DELETE FROM Cars WHERE ID = ?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, id);
            preparedStatement.execute();
            System.out.println("✅ Автомобиль удалён!");
        }
    }

    private static void updateCar() throws SQLException {
        int id = IO.readInt("\nВведите ID автомобиля для обновления: ");
        System.out.println("Введите новые данные:");
        String manufacturer = IO.readln("Производитель: ");
        String model = IO.readln("Модель: ");
        double engineVolume = IO.readDouble("Объём двигателя: ");
        int year = IO.readInt("Год выпуска: ");
        String color = IO.readln("Цвет: ");
        String carType = IO.readln("Тип кузова: ");

        String sql = "UPDATE Cars SET MANUFACTURER=?, MODEL=?, ENGINE_VOLUME=?, YEAR=?, COLOR=?, CAR_TYPE=? WHERE ID=?";

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, manufacturer);
            preparedStatement.setString(2, model);
            preparedStatement.setDouble(3, engineVolume);
            preparedStatement.setInt(4, year);
            preparedStatement.setString(5, color);
            preparedStatement.setString(6, carType);
            preparedStatement.setInt(7, id);

            preparedStatement.execute();
            System.out.println("✅ Автомобиль обновлён!");
        }
    }

    private static void printCars(ResultSet resultSet) throws SQLException {
        boolean hasData = false;
        while (resultSet.next()) {
            hasData = true;
            int id = resultSet.getInt("ID");
            String manufacturer = resultSet.getString("MANUFACTURER");
            String model = resultSet.getString("MODEL");
            double engineVolume = resultSet.getDouble("ENGINE_VOLUME");
            int year = resultSet.getInt("YEAR");
            String color = resultSet.getString("COLOR");
            String carType = resultSet.getString("CAR_TYPE");

            System.out.println("ID:" + id + " | " + manufacturer + " " + model +
                    " | " + engineVolume + "л | " + year + "г. | " + color + " | " + carType);
        }
        if (!hasData) {
            System.out.println("📭 Ничего не найдено");
        }
    }
}