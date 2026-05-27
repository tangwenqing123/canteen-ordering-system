package com.canteen.common.util;

import java.util.UUID;

public final class FileUtil {

    private FileUtil() {}

    public static String generateFilename(String originalFilename) {
        String ext = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) {
            ext = originalFilename.substring(dotIndex);
        }
        return UUID.randomUUID().toString().replace("-", "") + ext;
    }
}