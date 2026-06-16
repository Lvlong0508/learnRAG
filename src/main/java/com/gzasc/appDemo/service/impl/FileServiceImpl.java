package com.gzasc.appDemo.service.impl;

import com.gzasc.appDemo.dao.FileStorage;
import com.gzasc.appDemo.service.FileService;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class FileServiceImpl implements FileService {

    private final FileStorage fileStorage;

    public FileServiceImpl(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
    }

    @Override
    public List<FileStorage.FileRecord> getPendingFiles() {
        return fileStorage.getPendingFiles();
    }

    @Override
    public List<FileStorage.FileRecord> getFinishedFiles() {
        return fileStorage.getFinishedFiles();
    }

    @Override
    public boolean storeFile(File sourceFile) {
        return fileStorage.storeFile(sourceFile);
    }

    @Override
    public boolean moveToFinish(String fileName) {
        return fileStorage.moveToFinish(fileName);
    }

    @Override
    public boolean deleteFromFinish(String fileName) {
        return fileStorage.deleteFromFinish(fileName);
    }

    @Override
    public String getUploadDir() {
        return fileStorage.getUploadDir();
    }

    @Override
    public String getFinishDir() {
        return fileStorage.getFinishDir();
    }

    @Override
    public void setUploadDir(String uploadDir) {
        fileStorage.setUploadDir(uploadDir);
    }

    @Override
    public void setFinishDir(String finishDir) {
        fileStorage.setFinishDir(finishDir);
    }
}
