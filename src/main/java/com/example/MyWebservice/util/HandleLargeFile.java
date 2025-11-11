package com.example.MyWebservice.util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class HandleLargeFile {
    String filename;
    int sizeMB;

    public HandleLargeFile(String filename, int sizeMB){
        this.filename = filename;
        this.sizeMB = sizeMB;
        System.out.println(filename + ":" + sizeMB);
        try(FileOutputStream fileOutputStream = new FileOutputStream("A.txt")) {
            byte[] chunk = new byte[1024 * 1024]; //1MB chunk
            Arrays.fill(chunk, (byte) 'A');
            for (int i = 0; i < sizeMB; i++) {
                fileOutputStream.write(chunk);
            }
//            System.out.println(fileOutputStream.);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void UploadLargeFile(String filename, int sizeMB){

    }
}
