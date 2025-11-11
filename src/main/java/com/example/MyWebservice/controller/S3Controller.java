package com.example.MyWebservice.controller;

import com.amazonaws.services.s3.model.S3Object;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.example.MyWebservice.service.S3Service;

@RestController
@RequestMapping("/s3")
public class S3Controller {

    @Autowired
    private S3Service s3Service;

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file) throws Exception {
        try {
            s3Service.uploadFile(file.getOriginalFilename(), file.getInputStream(), null); // Add metadata if needed
            return "File uploaded successfully!";
        } catch (Exception e) {
            System.out.println(e);
            return "File uploading error";
        }
    }
//
//    @PostMapping("/download")
//    public S3Object downloadFile() throws Exception {
//        try {
//            s3Service.downloadFile(file);
//            return
//        }
//    }
    @PostMapping("/listObjects")
    public String listAllObjects () {
        s3Service.listObjects();
        return "List of objects done, check console";
    }
}
