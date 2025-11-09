import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class  parser {
    // Списки для хранения данных:
    private static List<String> finishLine = new ArrayList<>();  // Строки с "Data collected on-time"
    private static List<String> uuid = new ArrayList<>();        // Уникальные идентификаторы (UUID)
    private static List<String> finishTime = new ArrayList<>();  // Время окончания операций
    private static List<String> startTime = new ArrayList<>();   // Время начала операций

    public static void main(String[] args) throws IOException, ParseException {
        // Первое чтение файла: поиск строк с "Data collected on-time"
        BufferedReader logs = new BufferedReader(new FileReader("/Users/gleb-djan/Desktop/logs.txt"));
        searchDCOT(logs);  // Заполняет finishLine, uuid и finishTime
        logs.close();

        // Второе чтение файла: поиск соответствующих UUID для определения startTime
        logs = new BufferedReader(new FileReader("/Users/gleb-djan/Desktop/logs.txt"));
        searchDCCD(logs);  // Заполняет startTime
        logs.close();

        // Вывод извлеченных данных для отладки
        System.out.println("\n uuid: " + uuid + "\n\n");
        System.out.println("start time: " + startTime + "\n\n finish time: " + finishTime + "\n\n");

        // Парсинг строк времени в объекты Date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        List<Date> startDates = new ArrayList<>();
        List<Date> finishDates = new ArrayList<>();

        for (String st : startTime) {
            startDates.add(sdf.parse(st));  // Преобразует startTime в Date
        }
        for (String ft : finishTime) {
            finishDates.add(sdf.parse(ft));  // Преобразует finishTime в Date
        }

        // Вычисление разницы между finishTime и startTime (в миллисекундах)
        List<Long> timeDifferences = new ArrayList<>();
        for (int i = 0; i < startDates.size(); i++) {
            timeDifferences.add(finishDates.get(i).getTime() - startDates.get(i).getTime());
        }

        // Перевод миллисекунд в секунды
        List<Double> timeSeconds = new ArrayList<>();
        for (Long diff : timeDifferences) {
            timeSeconds.add(diff.doubleValue() / 1000);
        }

        // Расчет среднего времени выполнения
        double ans = timeSeconds.stream().mapToDouble(Double::doubleValue).sum() / timeSeconds.size();
        System.out.println("difference time: " + timeSeconds+ "\n\n" +"answer: "+"\n" + ans);
    }

    /**
     * Ищет строки с "Data collected on-time" и извлекает UUID + finishTime.
     * Останавливается после нахождения 18 строк.
     */
    private static void searchDCOT(BufferedReader logs) throws IOException {
        String line;
        while ((line = logs.readLine()) != null) {
            if (line.contains("Data collected on-time")) {
                finishLine.add(line);  // Сохраняет подходящие строки
            }
            if (finishLine.size() == 18) {  // Лимит строк для анализа
                break;
            }
        }
        // Извлечение UUID (символы 101-139) и времени (первые 23 символа)
        for (String fl : finishLine) {
            uuid.add(fl.substring(101, 139));
            finishTime.add(fl.substring(0, 23));
        }
    }

    /**
     * Ищет строки с UUID из списка и фразой ": 'dataCollectorCountDownLatch'",
     * чтобы определить startTime. Останавливается после 18 совпадений.
     */
    private static void searchDCCD(BufferedReader logs) throws IOException {
        String line;
        while ((line = logs.readLine()) != null) {
            for (String x : uuid) {
                if (line.contains(x) && line.contains(": 'dataCollectorCountDownLatch'")) {
                    startTime.add(line.substring(0, 23));  // Извлекает startTime
                    if (startTime.size() == 18) {  // Лимит совпадений
                        return;
                    }
                }
            }
        }
    }
}
