package hospitalms.service;

import hospitalms.config.Config;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BackupService {
    public boolean createDatabaseBackup(String destinationPath) {
        try {
            File destination = new File(destinationPath == null || destinationPath.isBlank()
                    ? "backups"
                    : destinationPath);
            if (!destination.exists() && !destination.mkdirs()) {
                System.out.println("BackupService: unable to create destination " + destination.getAbsolutePath());
                return false;
            }
            if (!destination.isDirectory()) {
                System.out.println("BackupService: destination is not a directory " + destination.getAbsolutePath());
                return false;
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            File backupFile = new File(destination, Config.DB_NAME + "-" + timestamp + ".sql");
            File logFile = new File(destination, Config.DB_NAME + "-" + timestamp + ".log");

            List<String> command = new ArrayList<>();
            command.add("mysqldump");
            command.add("-h");
            command.add(Config.DB_HOST);
            command.add("-P");
            command.add(Config.DB_PORT);
            command.add("-u");
            command.add(Config.DB_USER);
            if (Config.DB_PASSWORD != null && !Config.DB_PASSWORD.isBlank()) {
                command.add("-p" + Config.DB_PASSWORD);
            }
            command.add(Config.DB_NAME);

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectOutput(backupFile);
            builder.redirectError(logFile);
            Process process = builder.start();
            boolean finished = process.waitFor(60, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                writeFallbackLog(logFile, "Backup timed out after 60 seconds.");
                Files.deleteIfExists(backupFile.toPath());
                return false;
            }
            if (process.exitValue() != 0) {
                Files.deleteIfExists(backupFile.toPath());
                return false;
            }
            if (backupFile.length() == 0) {
                writeFallbackLog(logFile, "Backup command completed but produced an empty file.");
                Files.deleteIfExists(backupFile.toPath());
                return false;
            }
            Files.deleteIfExists(logFile.toPath());
            return true;
        } catch (Exception ex) {
            System.out.println("BackupService.createDatabaseBackup error: " + ex.getMessage());
            return false;
        }
    }

    private void writeFallbackLog(File logFile, String message) {
        try (FileWriter writer = new FileWriter(logFile, StandardCharsets.UTF_8, true)) {
            writer.write(message);
            writer.write(System.lineSeparator());
        } catch (Exception ex) {
            System.out.println("BackupService.writeFallbackLog error: " + ex.getMessage());
        }
    }
}
