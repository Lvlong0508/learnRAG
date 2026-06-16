package com.gzasc.appDemo.dao.impl;

import com.gzasc.appDemo.dao.FileStorage;
import com.gzasc.appDemo.util.FileTypeUtils;
import org.springframework.stereotype.Repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Repository
public class FileStorageImpl implements FileStorage {

    private static final Set<String> SUPPORTED_EXTENSIONS = FileTypeUtils.SUPPORTED_EXTENSIONS;
    private static final String INDEX_FILE_NAME = "index.txt";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String uploadDir = "file/upload";
    private String finishDir = "file/finish";

    @Override
    public String getUploadDir() {
        return resolveUploadDir().toString();
    }

    @Override
    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    @Override
    public String getFinishDir() {
        return resolveFinishDir().toString();
    }

    @Override
    public void setFinishDir(String finishDir) {
        this.finishDir = finishDir;
    }

    @Override
    public boolean storeFile(File sourceFile) {
        if (sourceFile == null || !sourceFile.exists() || !isSupportedFile(sourceFile)) {
            return false;
        }

        try {
            Path uploadPath = resolveUploadDir();

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalName = sourceFile.getName();
            String destName = System.currentTimeMillis() + "_" + originalName;
            Path destPath = uploadPath.resolve(destName);

            Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
            appendIndexRecord(uploadPath, destName, "上传时间");
            return true;
        } catch (IOException e) {
            System.out.println("文件存储发生问题" + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        try {
            Path filePath = resolveUploadDir().resolve(fileName);
            if (!Files.exists(filePath)) {
                return false;
            }
            Files.delete(filePath);
            removeIndexRecord(resolveUploadDir(), fileName);
            return true;
        } catch (IOException e) {
            System.out.println("文件删除失败" + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean moveToFinish(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        try {
            Path sourcePath = resolveUploadDir().resolve(fileName);
            if (!Files.exists(sourcePath)) {
                return false;
            }
            Path finishPath = resolveFinishDir();
            if (!Files.exists(finishPath)) {
                Files.createDirectories(finishPath);
            }
            Files.move(sourcePath, finishPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            removeIndexRecord(resolveUploadDir(), fileName);
            appendIndexRecord(finishPath, fileName, "完成时间");
            return true;
        } catch (IOException e) {
            System.out.println("文件移动失败" + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteFromFinish(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return false;
        }
        try {
            Path filePath = resolveFinishDir().resolve(fileName);
            if (!Files.exists(filePath)) {
                return false;
            }
            Files.delete(filePath);
            removeIndexRecord(resolveFinishDir(), fileName);
            return true;
        } catch (IOException e) {
            System.out.println("完成目录文件删除失败" + e.getMessage());
            return false;
        }
    }

    @Override
    public List<FileRecord> getPendingFiles() {
        return readIndexRecords(resolveUploadDir());
    }

    @Override
    public List<FileRecord> getFinishedFiles() {
        return readIndexRecords(resolveFinishDir());
    }

    private void appendIndexRecord(Path dir, String fileName, String timeLabel) throws IOException {
        Files.createDirectories(dir);
        Path indexPath = dir.resolve(INDEX_FILE_NAME);
        String record = fileName + "&" + LocalDateTime.now().format(DATE_TIME_FORMATTER) + System.lineSeparator();
        Files.writeString(indexPath, record, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
    }

    private void removeIndexRecord(Path dir, String fileName) throws IOException {
        Path indexPath = dir.resolve(INDEX_FILE_NAME);
        if (!Files.exists(indexPath)) {
            return;
        }
        List<String> remainingLines = Files.readAllLines(indexPath).stream()
            .filter(line -> !line.startsWith(fileName + "&"))
            .toList();
        Files.write(indexPath, remainingLines);
    }

    private List<FileRecord> readIndexRecords(Path dir) {
        Path indexPath = dir.resolve(INDEX_FILE_NAME);
        if (!Files.exists(indexPath)) {
            return List.of();
        }
        try {
            return Files.readAllLines(indexPath).stream()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.split("&", 2))
                .filter(parts -> parts.length == 2)
                .map(parts -> new FileRecord(parts[0], parts[1]))
                .toList();
        } catch (IOException e) {
            System.out.println("读取文件索引失败" + e.getMessage());
            return List.of();
        }
    }

    private boolean isSupportedFile(File file) {
        return FileTypeUtils.isSupported(file.getName());
    }

    private Path resolveUploadDir() {
        return resolveDir(uploadDir);
    }

    private Path resolveFinishDir() {
        return resolveDir(finishDir);
    }

    private Path resolveDir(String dir) {
        Path path = Paths.get(dir);
        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir"), dir);
        }
        return path.normalize();
    }
}
