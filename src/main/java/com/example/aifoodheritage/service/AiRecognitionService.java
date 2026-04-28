package com.example.aifoodheritage.service;

import com.example.aifoodheritage.vo.ai.AiRecognitionResult;

import java.io.File;

public interface AiRecognitionService {

    AiRecognitionResult recognize(File imageFile);
}
