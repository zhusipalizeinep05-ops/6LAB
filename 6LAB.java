import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

interface IShippingStrategy {
    double calculateShippingCost(double weight, double distance);
}
-
class StandardShippingStrategy implements IShippingStrategy {
    public double calculateShippingCost(double weight, double distance) {
        return weight * 0.5 + distance * 0.1;
    }
}

class ExpressShippingStrategy implements IShippingStrategy {
    public double calculateShippingCost(double weight, double distance) {
        return (weight * 0.75 + distance * 0.2) + 10.0;
    }
}

class InternationalShippingStrategy implements IShippingStrategy {
    public double calculateShippingCost(double weight, double distance) {
        return weight * 1.0 + distance * 0.5 + 15.0;
    }
}

class NightShippingStrategy implements IShippingStrategy {
    private final double nightSurcharge;
    public NightShippingStrategy(double nightSurcharge) {
        this.nightSurcharge = nightSurcharge;
    }
    public double calculateShippingCost(double weight, double distance) {
        return weight * 0.6 + distance * 0.15 + nightSurcharge;
    }
}

class DeliveryContext {
    private IShippingStrategy shippingStrategy;
    public void setShippingStrategy(IShippingStrategy strategy) {
        this.shippingStrategy = strategy;
    }
    public double calculateCost(double weight, double distance) {
        if (shippingStrategy == null) {
            throw new IllegalStateException("Стратегия доставки не установлена.");
        }
        return shippingStrategy.calculateShippingCost(weight, distance);
    }
}

interface IObserver {
    void update(float temperature);
}

interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers();
}

class WeatherStation implements ISubject {
    private final List<IObserver> observers = new ArrayList<>();
    private float temperature;
    public void registerObserver(IObserver observer) {
        if (observer == null) return;
        if (!observers.contains(observer)) observers.add(observer);
    }
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }
    public void notifyObservers() {
        for (IObserver observer : new ArrayList<>(observers)) {
            observer.update(temperature);
        }
    }
    public void setTemperature(float newTemperature) {
        System.out.println("Изменение температуры: " + newTemperature + "°C");
        this.temperature = newTemperature;
        notifyObservers();
    }
}

class WeatherDisplay implements IObserver {
    private final String name;
    public WeatherDisplay(String name) {
        this.name = name;
    }
    public void update(float temperature) {
        System.out.println(name + " показывает новую температуру: " + temperature + "°C");
    }
}

class EmailAlertObserver implements IObserver {
    private final String email;
    public EmailAlertObserver(String email) {
        this.email = email;
    }
    public void update(float temperature) {
        System.out.println("Отправлено email на " + email + ": температура " + temperature + "°C");
    }
}

class SoundAlertObserver implements IObserver {
    private final String deviceName;
    public SoundAlertObserver(String deviceName) {
        this.deviceName = deviceName;
    }
    public void update(float temperature) {
        System.out.println("Звуовое оповещение на " + deviceName + ": температура " + temperature + "°C");
    }
}

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println();
            System.out.println("Выберите режим: 1 - Strategy (расчет доставки), 2 - Observer (погодная станция), 0 - Выход");
            String mode = scanner.nextLine().trim();
            if (mode.equals("0")) {
                System.out.println("Выход.");
                break;
            }
            if (mode.equals("1")) {
                runStrategyDemo();
            } else if (mode.equals("2")) {
                runObserverDemo();
            } else {
                System.out.println("Неверный выбор, попробуйте снова.");
            }
        }
    }

    private static void runStrategyDemo() {
        DeliveryContext context = new DeliveryContext();
        System.out.println("Выберите тип доставки: 1 - Стандартная, 2 - Экспресс, 3 - Международная, 4 - Ночная");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                context.setShippingStrategy(new StandardShippingStrategy());
                break;
            case "2":
                context.setShippingStrategy(new ExpressShippingStrategy());
                break;
            case "3":
                context.setShippingStrategy(new InternationalShippingStrategy());
                break;
            case "4":
                System.out.println("Введите фиксированную надбавку за ночную доставку:");
                double surcharge = readNonNegativeDouble();
                context.setShippingStrategy(new NightShippingStrategy(surcharge));
                break;
            default:
                System.out.println("Неверный выбор.");
                return;
        }

        System.out.println("Введите вес посылки (кг):");
        double weight = readNonNegativeDouble();
        System.out.println("Введите расстояние доставки (км):");
        double distance = readNonNegativeDouble();

        try {
            double cost = context.calculateCost(weight, distance);
            System.out.printf("Стоимость доставки: %.2f%n", cost);
        } catch (IllegalStateException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    private static void runObserverDemo() {
        WeatherStation station = new WeatherStation();
        WeatherDisplay mobileApp = new WeatherDisplay("Мобильное приложение");
        WeatherDisplay billboard = new WeatherDisplay("Электронное табло");
        EmailAlertObserver emailAlert = new EmailAlertObserver("user@example.com");
        SoundAlertObserver soundAlert = new SoundAlertObserver("Колонка №1");

        station.registerObserver(mobileApp);
        station.registerObserver(billboard);
        station.registerObserver(emailAlert);
        station.registerObserver(soundAlert);

        System.out.println("Симуляция изменения температуры. Введите три значения температуры через Enter.");

        for (int i = 0; i < 3; i++) {
            Float temp = readFloatInput("Введите температуру (°C):");
            if (temp == null) {
                System.out.println("Некорректные данные. Прерывание симуляции.");
                return;
            }
            station.setTemperature(temp);
        }

        System.out.println("Удаляем электронное табло из подписчиков.");
        station.removeObserver(billboard);

        Float temp = readFloatInput("Введите следующую температуру (°C):");
        if (temp != null) {
            station.setTemperature(temp);
        } else {
            System.out.println("Некорректные данные.");
        }
    }

    private static double readNonNegativeDouble() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line.replace(',', '.'));
                if (value < 0) {
                    System.out.println("Значение не может быть отрицательным. Введите снова:");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод. Введите число:");
            }
        }
    }

    private static Float readFloatInput(String prompt) {
        System.out.println(prompt);
        String line = scanner.nextLine().trim();
        try {
            float v = Float.parseFloat(line.replace(',', '.'));
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}