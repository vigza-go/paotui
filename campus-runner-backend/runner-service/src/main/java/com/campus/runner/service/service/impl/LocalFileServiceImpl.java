package com.campus.runner.service.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.campus.runner.common.exception.BusinessException;
import com.campus.runner.service.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
public class LocalFileServiceImpl implements FileService {

    @Value("${file.upload.path:/tmp/uploads}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:http://localhost:8080/files}")
    private String urlPrefix;

    private static final List<String> IMAGE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");
    private static final List<String> FILE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "pdf", "doc", "docx", "xls", "xlsx", "txt", "zip");

    @Override
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        
        if (StrUtil.isBlank(extension) || !IMAGE_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException("不支持的图片格式，仅支持: " + String.join(", ", IMAGE_TYPES));
        }

        return uploadFile(file, "images");
    }

    @Override
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        
        if (StrUtil.isBlank(extension) || !FILE_TYPES.contains(extension.toLowerCase())) {
            throw new BusinessException("不支持的文件格式");
        }

        return uploadFile(file, "files");
    }

    @Override
    public void deleteFile(String fileUrl) {
        if (StrUtil.isBlank(fileUrl)) {
            return;
        }

        String filePath = fileUrl.replace(urlPrefix, uploadPath);
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
    }

    @Override
    public String getFileUrl(String filePath) {
        if (StrUtil.isBlank(filePath)) {
            return null;
        }
        if (filePath.startsWith("http")) {
            return filePath;
        }
        return urlPrefix + filePath.replace(uploadPath, "");
    }

    private String uploadFile(MultipartFile file, String category) {
        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = IdUtil.fastSimpleUUID() + "." + extension;
        
        String relativePath = "/" + category + "/" + datePath + "/" + newFilename;
        String fullPath = uploadPath + relativePath;
        
        File destFile = new File(fullPath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }

        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        return urlPrefix + relativePath;
    }
}
