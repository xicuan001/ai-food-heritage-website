package com.example.aifoodheritage.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONNull;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.example.aifoodheritage.properties.AiProperties;
import com.example.aifoodheritage.service.AiRecognitionService;
import com.example.aifoodheritage.util.AiFoodGuessHelper;
import com.example.aifoodheritage.vo.ai.AiRecognitionResult;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@ConditionalOnProperty(prefix = "ai", name = "mock-enabled", havingValue = "false")
public class RealAiRecognitionServiceImpl implements AiRecognitionService {

    private final RestTemplate restTemplate;

    private final AiProperties aiProperties;

    public RealAiRecognitionServiceImpl(RestTemplate restTemplate, AiProperties aiProperties) {
        this.restTemplate = restTemplate;
        this.aiProperties = aiProperties;
    }

    @Override
    public AiRecognitionResult recognize(File imageFile) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (StrUtil.isNotBlank(aiProperties.getApiKey())) {
                headers.setBearerAuth(aiProperties.getApiKey());
            }
            Map<String, Object> payload = buildZhipuPayload(imageFile);
            ResponseEntity<String> response = restTemplate.postForEntity(aiProperties.getApiUrl(),
                    new HttpEntity<>(payload, headers), String.class);
            return parseResponse(response.getBody(), imageFile.getName());
        } catch (Exception e) {
            return AiFoodGuessHelper.guess(imageFile.getName());
        }
    }

    private Map<String, Object> buildZhipuPayload(File imageFile) {
        String imageBase64 = Base64.encode(FileUtil.readBytes(imageFile));
        Map<String, Object> imagePart = new HashMap<>();
        imagePart.put("type", "image_url");
        imagePart.put("image_url", Map.of("url", imageBase64));

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("type", "text");
        textPart.put("text", """
                请识别这张地方特色美食图片。
                仅输出 JSON 对象，不要 markdown，不要解释，不要代码块。
                字段格式：
                {
                  "aiName": "美食名称",
                  "confidence": 0.95,
                  "description": "一句话描述这道美食及文化特征",
                  "foodCategory": "所属分类",
                  "region": "主要流行地区",
                  "isHeritage": 1,
                  "intro": "简介",
                  "history": "传承历史",
                  "ingredients": "主要用料",
                  "custom": "民俗文化",
                  "processText": "制作工艺简介",
                  "similarityFoods": ["相似美食1", "相似美食2", "相似美食3"]
                }
                要求：
                1. 如果看不清，也尽量给出最可能的判断。
                2. intro、history、ingredients、custom、processText 不能为空，尽量简洁真实。
                3. ingredients 使用中文顿号或逗号连接，不要返回数组。
                4. isHeritage 只能返回 0 或 1。
                """);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", List.of(imagePart, textPart));

        Map<String, Object> payload = new HashMap<>();
        payload.put("model", aiProperties.getModel());
        payload.put("messages", List.of(message));
        payload.put("thinking", Map.of("type", "disabled"));
        payload.put("stream", false);
        payload.put("temperature", 0.1);
        payload.put("max_tokens", 512);
        return payload;
    }

    private AiRecognitionResult parseResponse(String body, String fileName) {
        if (StrUtil.isBlank(body) || !JSONUtil.isTypeJSON(body)) {
            return AiFoodGuessHelper.guess(fileName);
        }
        JSONObject jsonObject = JSONUtil.parseObj(body);
        JSONObject target = extractResultObject(jsonObject);
        if (target == null) {
            return AiFoodGuessHelper.guess(fileName);
        }
        AiRecognitionResult result = new AiRecognitionResult();
        result.setAiName(findString(target, "aiName", "name", "foodName", "resultName"));
        String confidenceText = findString(target, "confidence", "score", "probability");
        result.setConfidence(StrUtil.isBlank(confidenceText) ? new BigDecimal("0.80") : new BigDecimal(confidenceText));
        result.setDescription(findString(target, "description", "desc", "intro", "content"));
        result.setFoodCategory(findString(target, "foodCategory", "category", "type"));
        result.setRegion(findString(target, "region", "area", "origin"));
        String heritageText = findString(target, "isHeritage", "heritage");
        result.setIsHeritage(parseHeritageValue(heritageText));
        result.setIntro(findString(target, "intro", "summary"));
        result.setHistory(findString(target, "history", "story", "originHistory"));
        result.setIngredients(findString(target, "ingredients", "ingredient", "materials"));
        result.setCustom(findString(target, "custom", "culture", "folkway"));
        result.setProcessText(findString(target, "processText", "process", "craft"));
        Object similarityFoods = target.get("similarityFoods");
        if (similarityFoods instanceof JSONArray array) {
            List<String> list = new ArrayList<>();
            for (Object item : array) {
                if (item != null && !(item instanceof JSONNull)) {
                    list.add(String.valueOf(item));
                }
            }
            result.setSimilarityFoods(list);
        }
        if (StrUtil.isBlank(result.getAiName())) {
            return AiFoodGuessHelper.guess(fileName);
        }
        if (result.getSimilarityFoods() == null || result.getSimilarityFoods().isEmpty()) {
            result.setSimilarityFoods(AiFoodGuessHelper.guess(fileName).getSimilarityFoods());
        }
        AiRecognitionResult fallback = AiFoodGuessHelper.guess(fileName);
        if (StrUtil.isBlank(result.getDescription())) {
            result.setDescription(fallback.getDescription());
        }
        if (StrUtil.isBlank(result.getFoodCategory())) {
            result.setFoodCategory(fallback.getFoodCategory());
        }
        if (StrUtil.isBlank(result.getRegion())) {
            result.setRegion(fallback.getRegion());
        }
        if (result.getIsHeritage() == null) {
            result.setIsHeritage(fallback.getIsHeritage());
        }
        if (StrUtil.isBlank(result.getIntro())) {
            result.setIntro(fallback.getIntro());
        }
        if (StrUtil.isBlank(result.getHistory())) {
            result.setHistory(fallback.getHistory());
        }
        if (StrUtil.isBlank(result.getIngredients())) {
            result.setIngredients(fallback.getIngredients());
        }
        if (StrUtil.isBlank(result.getCustom())) {
            result.setCustom(fallback.getCustom());
        }
        if (StrUtil.isBlank(result.getProcessText())) {
            result.setProcessText(fallback.getProcessText());
        }
        return result;
    }

    private JSONObject extractResultObject(JSONObject source) {
        if (source.containsKey("choices")) {
            JSONArray choices = source.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                if (message != null) {
                    Object content = message.get("content");
                    if (content instanceof String contentText) {
                        return parseJsonContent(contentText);
                    }
                }
            }
        }
        Object data = source.get("data");
        if (data instanceof JSONObject jsonData) {
            return jsonData;
        }
        return source;
    }

    private JSONObject parseJsonContent(String content) {
        if (StrUtil.isBlank(content)) {
            return null;
        }
        String trimmed = content.trim();
        if (JSONUtil.isTypeJSON(trimmed)) {
            return JSONUtil.parseObj(trimmed);
        }
        Matcher matcher = Pattern.compile("\\{[\\s\\S]*}").matcher(trimmed);
        if (matcher.find()) {
            String jsonText = matcher.group();
            if (JSONUtil.isTypeJSON(jsonText)) {
                return JSONUtil.parseObj(jsonText);
            }
        }
        return null;
    }

    private String findString(JSONObject jsonObject, String... keys) {
        for (String key : keys) {
            Object value = jsonObject.get(key);
            if (value != null && !(value instanceof JSONNull) && StrUtil.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }

    private Integer parseHeritageValue(String heritageText) {
        if (StrUtil.isBlank(heritageText)) {
            return null;
        }
        String normalized = heritageText.trim();
        if ("1".equals(normalized) || "true".equalsIgnoreCase(normalized) || normalized.contains("是")) {
            return 1;
        }
        if ("0".equals(normalized) || "false".equalsIgnoreCase(normalized) || normalized.contains("否")) {
            return 0;
        }
        return null;
    }
}
