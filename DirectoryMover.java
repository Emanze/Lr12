import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths; 
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DirectoryMover {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String outputFileName = "move_log.txt";

        Path sourceDir = null;
        Path destDir = null;

        try {
            // 1. Зчитуємо та ініціалізуємо шляхи
            System.out.print("Введіть шлях до вихідної директорії (звідки): ");
            sourceDir = Paths.get(scanner.nextLine());

            System.out.print("Введіть шлях до цільової директорії (куди): ");
            // Використовуємо Paths.get()
            destDir = Paths.get(scanner.nextLine());

            // 2. Перевіряємо, чи обидва шляхи є директоріями
            if (!Files.isDirectory(sourceDir)) {
                throw new NotDirectoryException("Вихідний шлях не є директорією: " + sourceDir);
            }
            if (!Files.isDirectory(destDir)) {
                System.out.println("Цільова директорія не існує, створюємо...");
                Files.createDirectories(destDir);
            }

            int movedFilesCount = 0;
            List<String> subdirectoryNames = new ArrayList<>();

            // 3. Використовуємо try-with-resources
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(sourceDir);
                 PrintWriter writer = new PrintWriter(outputFileName)) {

                System.out.println("Обробка директорії: " + sourceDir);

                for (Path entry : stream) {
                    if (Files.isDirectory(entry)) {
                        subdirectoryNames.add(entry.getFileName().toString());
                    } else if (Files.isRegularFile(entry)) {
                        Path destFile = destDir.resolve(entry.getFileName());
                        Files.move(entry, destFile, StandardCopyOption.REPLACE_EXISTING);
                        movedFilesCount++;
                        System.out.println("Переміщено: " + entry.getFileName());
                    }
                }
                
                // 7. Готуємо звіт
                String reportHeader = "--- Звіт про переміщення ---";
                String filesReport = "Кількість переміщених файлів: " + movedFilesCount;
                String dirHeader = "Знайдені піддиректорії (проігноровано):";

                // 8. Виводимо звіт на екран
                System.out.println("\n" + reportHeader);
                System.out.println(filesReport);
                System.out.println(dirHeader);

                // 9. Виводимо звіт у файл
                writer.println(reportHeader);
                writer.println(filesReport);
                writer.println(dirHeader);

                if (subdirectoryNames.isEmpty()) {
                    System.out.println(" (немає)");
                    writer.println(" (немає)");
                } else {
                    for (String dirName : subdirectoryNames) {
                        System.out.println(" - " + dirName);
                        writer.println(" - " + dirName);
                    }
                }
                
                System.out.println("\nЗвіт успішно збережено у " + outputFileName);

            } 

        } catch (InvalidPathException e) {
            System.err.println("Помилка: Неправильний формат шляху. " + e.getMessage());
        } catch (NotDirectoryException e) {
            System.err.println("Помилка: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Помилка під час операцій з файлами: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}