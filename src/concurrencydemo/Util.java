package concurrencydemo;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Util {
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    public static void log(String msg) {
        System.out.printf("%s [%s] %s%n", LocalTime.now().format(TF),
                Thread.currentThread().getName(), msg);
    }
}

