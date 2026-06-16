package com.gzasc.appDemo.service;

import com.gzasc.appDemo.dao.FileStorage;

import java.io.File;
import java.util.List;

public interface FileService {

    List<FileStorage.FileRecord> getPendingFiles();

    List<FileStorage.FileRecord> getFinishedFiles();

    boolean storeFile(File sourceFile);

    boolean moveToFinish(String fileName);

    boolean deleteFromFinish(String fileName);

    String getUploadDir();

    String getFinishDir();

    void setUploadDir(String uploadDir);

    void setFinishDir(String finishDir);
}
