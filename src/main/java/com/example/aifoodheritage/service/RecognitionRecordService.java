package com.example.aifoodheritage.service;

import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface RecognitionRecordService {

    AiRecognitionRecordVO recognizeAndSave(MultipartFile file);

    List<AiRecognitionRecordVO> listByCurrentUser();

    Long addToArchive(Long recordId);
}
