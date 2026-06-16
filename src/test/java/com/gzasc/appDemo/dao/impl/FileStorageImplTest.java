package com.gzasc.appDemo.dao.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageImplTest {

    @TempDir
    private Path tempDir;

    @Test
    void storeFileRejectsUnsupportedFileType() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        storage.setUploadDir(tempDir.resolve("upload").toString());
        Path source = Files.writeString(tempDir.resolve("test.txt"), "text");

        assertFalse(storage.storeFile(source.toFile()));
    }

    @Test
    void storeFileAcceptsSupportedOfficeFileType() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        storage.setUploadDir(tempDir.resolve("upload").toString());
        Path source = Files.writeString(tempDir.resolve("test.docx"), "docx");

        assertTrue(storage.storeFile(source.toFile()));
    }

    @Test
    void storeFileAddsUploadIndexRecord() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path uploadDir = tempDir.resolve("upload");
        storage.setUploadDir(uploadDir.toString());
        Path source = Files.writeString(tempDir.resolve("test.docx"), "docx");

        assertTrue(storage.storeFile(source.toFile()));

        String index = Files.readString(uploadDir.resolve("index.txt"));
        assertTrue(index.matches("(?s).*test\\.docx&\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*"));
        assertFalse(index.contains("上传时间"));
    }

    @Test
    void moveToFinishMovesFileFromUploadToFinish() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path uploadDir = tempDir.resolve("upload");
        Path finishDir = tempDir.resolve("finish");
        storage.setUploadDir(uploadDir.toString());
        storage.setFinishDir(finishDir.toString());
        Files.createDirectories(uploadDir);
        Files.writeString(uploadDir.resolve("test.docx"), "docx");

        assertTrue(storage.moveToFinish("test.docx"));
        assertFalse(Files.exists(uploadDir.resolve("test.docx")));
        assertTrue(Files.exists(finishDir.resolve("test.docx")));
    }

    @Test
    void moveToFinishMovesIndexRecord() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path uploadDir = tempDir.resolve("upload");
        Path finishDir = tempDir.resolve("finish");
        storage.setUploadDir(uploadDir.toString());
        storage.setFinishDir(finishDir.toString());
        Files.createDirectories(uploadDir);
        Files.writeString(uploadDir.resolve("test.docx"), "docx");
        Files.writeString(uploadDir.resolve("index.txt"), "test.docx&2026-06-16 10:00:00\n");

        assertTrue(storage.moveToFinish("test.docx"));

        String uploadIndex = Files.readString(uploadDir.resolve("index.txt"));
        String finishIndex = Files.readString(finishDir.resolve("index.txt"));
        assertFalse(uploadIndex.contains("test.docx"));
        assertTrue(finishIndex.matches("(?s).*test\\.docx&\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*"));
        assertFalse(finishIndex.contains("完成时间"));
    }

    @Test
    void deleteFileRemovesUploadIndexRecord() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path uploadDir = tempDir.resolve("upload");
        storage.setUploadDir(uploadDir.toString());
        Files.createDirectories(uploadDir);
        Files.writeString(uploadDir.resolve("test.docx"), "docx");
        Files.writeString(uploadDir.resolve("index.txt"), "test.docx&2026-06-16 10:00:00\n");

        assertTrue(storage.deleteFile("test.docx"));

        String uploadIndex = Files.readString(uploadDir.resolve("index.txt"));
        assertFalse(uploadIndex.contains("test.docx"));
    }

    @Test
    void getPendingFilesReadsUploadIndexRecords() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path uploadDir = tempDir.resolve("upload");
        storage.setUploadDir(uploadDir.toString());
        Files.createDirectories(uploadDir);
        Files.writeString(uploadDir.resolve("index.txt"), "a.docx&2026-06-16 10:00:00\nb.xlsx&2026-06-16 11:00:00\n");

        assertEquals(2, storage.getPendingFiles().size());
        assertEquals("a.docx", storage.getPendingFiles().get(0).fileName());
        assertEquals("2026-06-16 10:00:00", storage.getPendingFiles().get(0).time());
        assertEquals("b.xlsx", storage.getPendingFiles().get(1).fileName());
        assertEquals("2026-06-16 11:00:00", storage.getPendingFiles().get(1).time());
    }

    @Test
    void getFinishedFilesReadsFinishIndexRecords() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path finishDir = tempDir.resolve("finish");
        storage.setFinishDir(finishDir.toString());
        Files.createDirectories(finishDir);
        Files.writeString(finishDir.resolve("index.txt"), "done.pptx&2026-06-16 12:00:00\n");

        assertEquals(1, storage.getFinishedFiles().size());
        assertEquals("done.pptx", storage.getFinishedFiles().get(0).fileName());
        assertEquals("2026-06-16 12:00:00", storage.getFinishedFiles().get(0).time());
    }

    @Test
    void deleteFromFinishDeletesFileAndIndexRecord() throws Exception {
        FileStorageImpl storage = new FileStorageImpl();
        Path finishDir = tempDir.resolve("finish");
        storage.setFinishDir(finishDir.toString());
        Files.createDirectories(finishDir);
        Files.writeString(finishDir.resolve("test.docx"), "docx");
        Files.writeString(finishDir.resolve("index.txt"), "test.docx&2026-06-16 12:00:00\n");

        assertTrue(storage.deleteFromFinish("test.docx"));
        assertFalse(Files.exists(finishDir.resolve("test.docx")));
        String index = Files.readString(finishDir.resolve("index.txt"));
        assertFalse(index.contains("test.docx"));
    }
}
