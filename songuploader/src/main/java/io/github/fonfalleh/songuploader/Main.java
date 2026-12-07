package io.github.fonfalleh.songuploader;

import java.net.URI;

public class Main {

    static void main(String[] args) {

        boolean recursive = false;
        String url = "http://localhost:7070/formupload";
        String path = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-r" -> recursive = true; // TODO not really recursive...
                case "-u" -> url = args[++i];
                default -> path = args[i];
            }
        }

        if (path == null) {
            return;
        }

        URI uri = URI.create(url);
        if (recursive) {
            FormUploadHelper.uploadSubdirectories(path, uri);
        } else {
            FormUploadHelper.uploadOneDirectory(path, uri);
        }
    }
}
