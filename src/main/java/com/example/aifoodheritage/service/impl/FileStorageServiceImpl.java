package com.example.aifoodheritage.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.properties.FileStorageProperties;
import com.example.aifoodheritage.service.FileStorageService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final FileStorageProperties fileStorageProperties;

    public FileStorageServiceImpl(FileStorageProperties fileStorageProperties) {
        this.fileStorageProperties = fileStorageProperties;
    }

    @PostConstruct
    public void init() {
        FileUtil.mkdir(fileStorageProperties.getUploadPath() + File.separator + "images");
        FileUtil.mkdir(fileStorageProperties.getUploadPath() + File.separator + "audio");
        FileUtil.mkdir(fileStorageProperties.getUploadPath() + File.separator + "recognition");
    }

    @Override
    public String store(MultipartFile file, String moduleFolder) {
        return buildAccessUrl(storeAndGetFile(file, moduleFolder));
    }

    @Override
    public File storeAndGetFile(MultipartFile file, String moduleFolder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "上传文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.extName(originalFilename);
        String fileName = IdUtil.simpleUUID() + (suffix.isEmpty() ? "" : "." + suffix);
        File dir = new File(fileStorageProperties.getUploadPath(), moduleFolder);
        FileUtil.mkdir(dir);
        File targetFile = new File(dir, fileName);
        try (InputStream inputStream = file.getInputStream()) {
            FileUtil.writeFromStream(inputStream, targetFile);
        } catch (Exception e) {
            log.error("file save error, target={}", targetFile.getAbsolutePath(), e);
            throw new BusinessException(500, "文件保存失败");
        }
        return targetFile;
    }

    private String buildAccessUrl(File file) {
        String uploadRoot = new File(fileStorageProperties.getUploadPath()).getAbsolutePath();
        String filePath = file.getAbsolutePath();
        String relativePath = filePath.substring(uploadRoot.length()).replace(File.separatorChar, '/');
        return fileStorageProperties.getAccessPattern() + relativePath.replaceFirst("^/", "");
    }
}
