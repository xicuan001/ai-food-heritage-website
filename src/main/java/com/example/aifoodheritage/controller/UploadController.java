package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.service.FileStorageService;
import com.example.aifoodheritage.util.AuthUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final FileStorageService fileStorageService;

    public UploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/image")
    public ApiResponse<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        AuthUtils.requireLogin();
        String url = fileStorageService.store(file, "images");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return ApiResponse.success(result);
    }

    @PostMapping("/audio")
    public ApiResponse<Map<String, String>> uploadAudio(@RequestParam("file") MultipartFile file) {
        AuthUtils.requireLogin();
        String url = fileStorageService.store(file, "audio");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return ApiResponse.success(result);
    }
}
