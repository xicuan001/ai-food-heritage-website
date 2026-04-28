package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.service.RecognitionRecordService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/ai-recognition")
public class AiRecognitionController {

    private final RecognitionRecordService recognitionRecordService;

    public AiRecognitionController(RecognitionRecordService recognitionRecordService) {
        this.recognitionRecordService = recognitionRecordService;
    }

    @PostMapping("/recognize")
    public ApiResponse<AiRecognitionRecordVO> recognize(@RequestParam("file") MultipartFile file) {
        AuthUtils.requireLogin();
        return ApiResponse.success(recognitionRecordService.recognizeAndSave(file));
    }

    @PostMapping("/archive/{recordId}")
    public ApiResponse<Long> addToArchive(@PathVariable Long recordId) {
        AuthUtils.requireAdmin();
        return ApiResponse.success("加入档案库成功", recognitionRecordService.addToArchive(recordId));
    }
}
