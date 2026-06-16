package com.gzasc.appDemo.task;

import com.gzasc.appDemo.service.FileService;
import com.gzasc.appDemo.service.RAGService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

@Component
public class FileProcessingTask {

    private final RAGService ragService;
    private final FileService fileService;
    private final TaskScheduler taskScheduler;
    private ScheduledFuture<?> scheduledFuture;
    private int fixedDelay;

    public FileProcessingTask(
        RAGService ragService,
        FileService fileService,
        TaskScheduler taskScheduler,
        @Value("${file-processing.fixed-delay:10000}") int fixedDelay
    ) {
        this.ragService = ragService;
        this.fileService = fileService;
        this.taskScheduler = taskScheduler;
        this.fixedDelay = fixedDelay;
    }

    @PostConstruct
    public void start() {
        schedule();
    }

    public void reschedule(int fixedDelay) {
        this.fixedDelay = fixedDelay;
        schedule();
    }

    public int getFixedDelay() {
        return fixedDelay;
    }

    private void schedule() {
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
        }
        scheduledFuture = taskScheduler.scheduleWithFixedDelay(this::processUploadedFiles, fixedDelay);
    }

    private void processUploadedFiles() {
        Path uploadDir = Path.of(fileService.getUploadDir());
        if (!Files.isDirectory(uploadDir)) {
            return;
        }

        List<Path> files = listUploadedFiles(uploadDir);
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            boolean success = ragService.input(file.toString());
            if (success) {
                fileService.moveToFinish(fileName);
            }
        }
    }

    private List<Path> listUploadedFiles(Path uploadDir) {
        try (var stream = Files.list(uploadDir)) {
            return stream
                .filter(Files::isRegularFile)
                .filter(path -> !path.getFileName().toString().equals("index.txt"))
                .toList();
        } catch (IOException e) {
            System.out.println("读取上传目录失败" + e.getMessage());
            return List.of();
        }
    }
}
