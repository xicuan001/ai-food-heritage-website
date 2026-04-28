package com.example.aifoodheritage.service.impl;

import com.example.aifoodheritage.service.AiRecognitionService;
import com.example.aifoodheritage.util.AiFoodGuessHelper;
import com.example.aifoodheritage.vo.ai.AiRecognitionResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
@ConditionalOnProperty(prefix = "ai", name = "mock-enabled", havingValue = "true", matchIfMissing = true)
public class MockAiRecognitionServiceImpl implements AiRecognitionService {

    @Override
    public AiRecognitionResult recognize(File imageFile) {
        return AiFoodGuessHelper.guess(imageFile == null ? null : imageFile.getName());
    }
}
