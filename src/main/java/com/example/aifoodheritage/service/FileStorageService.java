package com.example.aifoodheritage.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;

public interface FileStorageService {

    String store(MultipartFile file, String moduleFolder);

    File storeAndGetFile(MultipartFile file, String moduleFolder);
}
