package com.campus.runner.service.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    String uploadImage(MultipartFile file);

    String uploadFile(MultipartFile file);

    void deleteFile(String fileUrl);

    String getFileUrl(String filePath);
}
