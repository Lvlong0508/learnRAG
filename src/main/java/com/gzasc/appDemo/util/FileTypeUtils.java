package com.gzasc.appDemo.util;

import java.util.Set;

public class FileTypeUtils {

    public static final Set<String> SUPPORTED_EXTENSIONS = Set.of("doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");
    public static final String SUPPORTED_EXTENSIONS_DISPLAY = "*.doc; *.docx; *.xls; *.xlsx; *.ppt; *.pptx; *.txt";

    public static boolean isSupported(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return false;
        }
        String extension = fileName.substring(dotIndex + 1).toLowerCase();
        return SUPPORTED_EXTENSIONS.contains(extension);
    }
}
