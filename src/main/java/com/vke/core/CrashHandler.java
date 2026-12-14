package com.vke.core;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class CrashHandler {
    static {
        init();
    }

    private static void init() {
        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();
        if (!arch.equals("amd64") && !arch.equals("x86_64"))  {
            return;
        }

        String filename;
        if (os.contains("linux")) {
            filename = "libvkeCrashHandler64.so";
        } else if (os.contains("win")) {
            filename = "vkeCrashHandler64.dll";
        } else {
            return;
        }

        try (InputStream stream = CrashHandler.class.getResourceAsStream("/" + filename)) {
            if (stream == null) return;

            String suffix = filename.substring(filename.lastIndexOf('.'));
            Path temp = Files.createTempFile("vkeCrashHandler64", suffix);

            Files.copy(stream, temp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            temp.toFile().deleteOnExit();

            System.load(temp.toAbsolutePath().toString());
        } catch (Throwable ignore) {}
    }

    public static native void openDialog(String message, int code);
}
