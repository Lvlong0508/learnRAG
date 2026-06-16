package com.gzasc.appDemo.dao;

import java.io.File;
import java.util.List;

public interface FileStorage {
    record FileRecord(String fileName, String time) {
    }

    /**
     * 将指定文件存储到项目的 file/upload 目录下
     * @param sourceFile 源文件
     * @return 存储成功返回true，否则返回false
     */
    boolean storeFile(File sourceFile);

    /**
     * 获取当前上传目录路径
     */
    String getUploadDir();

    /**
     * 更新上传目录路径
     */
    void setUploadDir(String uploadDir);

    /**
     * 获取当前完成目录路径
     */
    String getFinishDir();

    /**
     * 更新完成目录路径
     */
    void setFinishDir(String finishDir);

    /**
     * 删除上传目录下的指定文件
     * @param fileName 文件名
     * @return 删除成功返回true，文件不存在或删除失败返回false
     */
    boolean deleteFile(String fileName);

    /**
     * 将上传目录下的指定文件移动到完成目录
     * @param fileName 文件名
     * @return 移动成功返回true，否则返回false
     */
    boolean moveToFinish(String fileName);

    /**
     * 获取上传目录 index.txt 中的未处理文件记录
     */
    List<FileRecord> getPendingFiles();

    /**
     * 获取完成目录 index.txt 中的已处理文件记录
     */
    List<FileRecord> getFinishedFiles();

    /**
     * 删除完成目录下的指定文件
     * @param fileName 文件名
     * @return 删除成功返回true，否则返回false
     */
    boolean deleteFromFinish(String fileName);
}
