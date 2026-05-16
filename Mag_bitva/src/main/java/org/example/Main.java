package org.example;

import org.example.model.ConcreteMissionBuilder;
import org.example.model.Director;
import org.example.model.Mission;
import org.example.model.RawMissionData;
import org.example.parsers.MissionParseException;
import org.example.parsers.MissionParserChain;
import org.example.report.JsonMissionReportStrategy;
import org.example.report.MissionReportNavigator;
import org.example.report.MissionReportStrategy;
import org.example.report.TextMissionReportStrategy;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final String DEFAULT_MISSION_FILE = "Mission A1.json";
    private static final String DEFAULT_REPORT_FORMAT = "text";

    public static void main(String[] args) {
        LaunchOptions options;
        try {
            options = parseArgs(args);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка запуска: " + e.getMessage());
            printUsage();
            return;
        }

        if (options.showHelp()) {
            printUsage();
            return;
        }

        String inputPath = options.useDefaultMission()
                ? DEFAULT_MISSION_FILE
                : options.inputPath();

        if (inputPath == null || inputPath.isBlank()) {
            inputPath = readMissionPathFromConsole();
        }

        if (inputPath == null || inputPath.isBlank()) {
            System.out.println("Путь к миссии не указан. Для запуска без ввода пути используйте флаг --default.");
            printUsage();
            return;
        }

        Path missionPath = resolveMissionPath(inputPath);
        File file = missionPath.toFile();
        if (!file.exists() || file.isDirectory()) {
            System.out.println("Файл не найден: " + missionPath.toAbsolutePath());
            return;
        }

        try {
            RawMissionData rawData = MissionParserChain.parse(file);
            Director director = new Director(new ConcreteMissionBuilder());
            Mission mission = director.constructMission(rawData);

            MissionReportStrategy strategy = createReportStrategy(options.reportFormat());
            MissionReportNavigator navigator = new MissionReportNavigator(strategy);
            System.out.println(navigator.createReport(mission));
        } catch (MissionParseException e) {
            System.out.println("Ошибка разбора файла: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка запуска: " + e.getMessage());
            printUsage();
        }
    }

    private static String readMissionPathFromConsole() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите имя файла из src/main/resources или полный путь к файлу миссии: ");
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static Path resolveMissionPath(String inputPath) {
        Path path = Path.of(inputPath);
        if (path.isAbsolute() || Files.exists(path)) {
            return path.normalize();
        }
        return defaultResourcesDir().resolve(inputPath).normalize();
    }

    private static Path defaultResourcesDir() {
        Path resources = Path.of("src", "main", "resources");
        if (Files.isDirectory(resources)) {
            return resources;
        }

        Path resourcesFromTarget = Path.of("..", "src", "main", "resources");
        if (Files.isDirectory(resourcesFromTarget)) {
            return resourcesFromTarget;
        }

        return resources;
    }

    private static MissionReportStrategy createReportStrategy(String reportFormat) {
        return switch (reportFormat.toLowerCase()) {
            case "text" -> new TextMissionReportStrategy();
            case "json" -> new JsonMissionReportStrategy();
            default -> throw new IllegalArgumentException("Неизвестный формат отчёта: " + reportFormat);
        };
    }

    private static LaunchOptions parseArgs(String[] args) {
        boolean useDefaultMission = false;
        boolean showHelp = false;
        String reportFormat = DEFAULT_REPORT_FORMAT;
        List<String> pathParts = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--default", "-d" -> useDefaultMission = true;
                case "--help", "-h" -> showHelp = true;
                case "--format" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("После --format нужно указать text или json");
                    }
                    reportFormat = args[++i];
                }
                default -> {
                    if (arg.startsWith("--format=")) {
                        reportFormat = arg.substring("--format=".length());
                    } else {
                        pathParts.add(arg);
                    }
                }
            }
        }

        String inputPath = pathParts.isEmpty() ? null : String.join(" ", pathParts);
        return new LaunchOptions(useDefaultMission, showHelp, reportFormat, inputPath);
    }

    private static void printUsage() {
        System.out.println();
        System.out.println("Запуск:");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=org.example.Main");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=org.example.Main -Dexec.args=\"Mission A1.json\"");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=org.example.Main -Dexec.args=\"--default\"");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=org.example.Main -Dexec.args=\"--default --format json\"");
        System.out.println();
        System.out.println("Флаги:");
        System.out.println("  --default, -d            запустить Mission A1.json из src/main/resources без ввода пути");
        System.out.println("  --format text|json      выбрать формат отчёта");
    }

    private record LaunchOptions(
            boolean useDefaultMission,
            boolean showHelp,
            String reportFormat,
            String inputPath
    ) {
    }
}
