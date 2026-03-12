import java.util.*;

// --- 1. ADAPTER (Система електроживлення) ---
interface ChargingStation { void chargeWithTypeC(); }
class OldPowerBank {
    void providePowerViaUsb() { System.out.println("[USB] Подача живлення 5V..."); }
}
class PowerAdapter implements ChargingStation {
    private OldPowerBank oldBank;
    public PowerAdapter(OldPowerBank bank) { this.oldBank = bank; }
    @Override public void chargeWithTypeC() {
        System.out.println("[Adapter] Перетворення сигналу USB -> Type-C...");
        oldBank.providePowerViaUsb();
        System.out.println("[Adapter] Зарядка стабільна.");
    }
}

// --- 2. BRIDGE (Пульти та пристрої) ---
interface Device {
    boolean isEnabled();
    void enable();
    void disable();
    int getVolume();
    void setVolume(int percent);
}
class Radio implements Device {
    private boolean on = false;
    private int volume = 30;
    public boolean isEnabled() { return on; }
    public void enable() { on = true; System.out.println("Радіо увімкнено."); }
    public void disable() { on = false; System.out.println("Радіо вимкнено."); }
    public int getVolume() { return volume; }
    public void setVolume(int v) { this.volume = v; System.out.println("Гучність Радіо: " + v + "%"); }
}
abstract class RemoteControl {
    protected Device device;
    protected RemoteControl(Device d) { this.device = d; }
    void togglePower() { if (device.isEnabled()) device.disable(); else device.enable(); }
}
class AdvancedRemote extends RemoteControl {
    public AdvancedRemote(Device d) { super(d); }
    void mute() { System.out.println("Кнопка Mute натиснута."); device.setVolume(0); }
}

// --- 3. COMPOSITE (Файловий менеджер з підрахунком розміру) ---
interface FileSystem { void print(String indent); int getSize(); }
class File implements FileSystem {
    private String name;
    private int size;
    public File(String n, int s) { this.name = n; this.size = s; }
    public void print(String indent) { System.out.println(indent + " - Файл: " + name + " (" + size + "KB)"); }
    public int getSize() { return size; }
}
class Folder implements FileSystem {
    private String name;
    private List<FileSystem> children = new ArrayList<>();
    public Folder(String n) { this.name = n; }
    public void add(FileSystem item) { children.add(item); }
    public void print(String indent) {
        System.out.println(indent + "+ Папка: " + name);
        for (FileSystem item : children) item.print(indent + "  ");
    }
    public int getSize() {
        int total = 0;
        for (FileSystem item : children) total += item.getSize();
        return total;
    }
}

// --- 4. DECORATOR (Багаторівневі сповіщення) ---
interface Notifier { void send(String msg); }
class EmailNotifier implements Notifier {
    public void send(String msg) { System.out.println("EMAIL: " + msg); }
}
abstract class BaseDecorator implements Notifier {
    protected Notifier wrapper;
    public BaseDecorator(Notifier n) { this.wrapper = n; }
    public void send(String msg) { wrapper.send(msg); }
}
class SMSDecorator extends BaseDecorator {
    public SMSDecorator(Notifier n) { super(n); }
    public void send(String msg) { super.send(msg); System.out.println("SMS: " + msg); }
}
class SlackDecorator extends BaseDecorator {
    public SlackDecorator(Notifier n) { super(n); }
    public void send(String msg) { super.send(msg); System.out.println("SLACK: " + msg); }
}

// --- 5. FACADE (Розумний будинок) ---
class Lights { void on() { System.out.println("Світло плавно вмикається..."); } }
class CoffeeMachine { void makeCoffee() { System.out.println("Кава готується..."); } }
class SmartHomeFacade {
    private Lights lights = new Lights();
    private CoffeeMachine coffee = new CoffeeMachine();
    public void wakeUp() {
        System.out.println("=== Режим 'Ранок' активовано ===");
        lights.on();
        coffee.makeCoffee();
        System.out.println("Гарного дня!");
    }
}

// --- 6. FLYWEIGHT (Оптимізація ігрових об'єктів) ---
class TreeType {
    private String name, color, texture;
    public TreeType(String n, String c, String t) { this.name = n; this.color = c; this.texture = t; }
    public void draw(int x, int y) { System.out.println("Дерево " + name + " [" + color + "] намальовано в " + x + "," + y); }
}
class ForestFactory {
    private static Map<String, TreeType> treeTypes = new HashMap<>();
    public static TreeType getTreeType(String name, String color, String texture) {
        String key = name + color + texture;
        if (!treeTypes.containsKey(key)) {
            treeTypes.put(key, new TreeType(name, color, texture));
            System.out.println("[Flyweight] Створено новий тип об'єкта: " + name);
        }
        return treeTypes.get(key);
    }
}

// --- 7. PROXY (Захищений доступ до БД) ---
interface Database { void request(String user, String sql); }
class RealDatabase implements Database {
    @Override public void request(String user, String sql) { System.out.println("БД виконує запит '" + sql + "' для " + user); }
}
class SecurityProxy implements Database {
    private RealDatabase db = new RealDatabase();
    @Override public void request(String user, String sql) {
        if ("admin".equalsIgnoreCase(user)) {
            System.out.println("[Proxy] Доступ дозволено.");
            db.request(user, sql);
        } else {
            System.out.println("[Proxy] ВІДМОВА: Користувач " + user + " не має прав!");
        }
    }
}

// === MAIN ===
public class Main {
    public static void main(String[] args) {
        System.out.println("--- 1. ADAPTER (Електроніка) ---");
        ChargingStation charge = new PowerAdapter(new OldPowerBank());
        charge.chargeWithTypeC();

        System.out.println("\n--- 2. BRIDGE (Керування пристроями) ---");
        Radio radio = new Radio();
        AdvancedRemote remote = new AdvancedRemote(radio);
        remote.togglePower();
        remote.mute();

        System.out.println("\n--- 3. COMPOSITE (Файлова система) ---");
        Folder root = new Folder("C:");
        Folder music = new Folder("Music");
        music.add(new File("song.mp3", 5000));
        music.add(new File("hit.wav", 12000));
        root.add(music);
        root.add(new File("readme.txt", 10));
        root.print("");
        System.out.println("Загальний розмір: " + root.getSize() + " KB");

        System.out.println("\n--- 4. DECORATOR (Система сповіщень) ---");
        // Комбінуємо 3 канали сповіщень
        Notifier allInOne = new SlackDecorator(new SMSDecorator(new EmailNotifier()));
        allInOne.send("Важливе оновлення системи!");

        System.out.println("\n--- 5. FACADE (Розумний будинок) ---");
        new SmartHomeFacade().wakeUp();

        System.out.println("\n--- 6. FLYWEIGHT (Рендеринг лісу) ---");
        TreeType oak = ForestFactory.getTreeType("Дуб", "Зелений", "Кора_1");
        oak.draw(10, 10);
        oak.draw(25, 40); // Використає той самий об'єкт
        System.out.println("Всього створено типів об'єктів: 1");

        System.out.println("\n--- 7. PROXY (Безпека бази даних) ---");
        Database secureDb = new SecurityProxy();
        secureDb.request("guest", "DELETE FROM users"); // Відмова
        secureDb.request("admin", "SELECT * FROM orders"); // Успіх
    }
}