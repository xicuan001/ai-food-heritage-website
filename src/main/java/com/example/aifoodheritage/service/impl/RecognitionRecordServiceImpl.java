package com.example.aifoodheritage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aifoodheritage.entity.AiRecognitionRecord;
import com.example.aifoodheritage.entity.FoodArchive;
import com.example.aifoodheritage.entity.FoodCategory;
import com.example.aifoodheritage.exception.BusinessException;
import com.example.aifoodheritage.mapper.AiRecognitionRecordMapper;
import com.example.aifoodheritage.mapper.FoodArchiveMapper;
import com.example.aifoodheritage.mapper.FoodCategoryMapper;
import com.example.aifoodheritage.service.AiRecognitionService;
import com.example.aifoodheritage.service.FileStorageService;
import com.example.aifoodheritage.service.RecognitionRecordService;
import com.example.aifoodheritage.util.UserContext;
import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import com.example.aifoodheritage.vo.ai.AiRecognitionResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class RecognitionRecordServiceImpl implements RecognitionRecordService {

    private final FileStorageService fileStorageService;

    private final AiRecognitionService aiRecognitionService;

    private final AiRecognitionRecordMapper recordMapper;

    private final FoodArchiveMapper archiveMapper;

    private final FoodCategoryMapper categoryMapper;

    public RecognitionRecordServiceImpl(FileStorageService fileStorageService,
                                        AiRecognitionService aiRecognitionService,
                                        AiRecognitionRecordMapper recordMapper,
                                        FoodArchiveMapper archiveMapper,
                                        FoodCategoryMapper categoryMapper) {
        this.fileStorageService = fileStorageService;
        this.aiRecognitionService = aiRecognitionService;
        this.recordMapper = recordMapper;
        this.archiveMapper = archiveMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public AiRecognitionRecordVO recognizeAndSave(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请上传图片");
        }
        File localFile = fileStorageService.storeAndGetFile(file, "recognition");
        String imageUrl = "/uploads/recognition/" + localFile.getName();
        AiRecognitionResult result = aiRecognitionService.recognize(localFile);
        FoodArchive matchedArchive = findMatchedArchive(result.getAiName());
        AiRecognitionRecord record = new AiRecognitionRecord();
        record.setUserId(UserContext.getUserId());
        record.setImageUrl(imageUrl);
        record.setAiName(result.getAiName());
        record.setConfidence(result.getConfidence());
        record.setDescription(result.getDescription());
        record.setFoodCategory(result.getFoodCategory());
        record.setRegion(result.getRegion());
        record.setIsHeritage(result.getIsHeritage());
        record.setIntro(result.getIntro());
        record.setHistory(result.getHistory());
        record.setIngredients(result.getIngredients());
        record.setCustom(result.getCustom());
        record.setProcessText(result.getProcessText());
        record.setSimilarityFoods(joinSimilarityFoods(result.getSimilarityFoods()));
        record.setArchiveId(matchedArchive == null ? null : matchedArchive.getId());
        recordMapper.insert(record);
        return buildRecordVO(record, matchedArchive, result.getSimilarityFoods());
    }

    @Override
    public List<AiRecognitionRecordVO> listByCurrentUser() {
        List<AiRecognitionRecord> records = recordMapper.selectList(new LambdaQueryWrapper<AiRecognitionRecord>()
                .eq(AiRecognitionRecord::getUserId, UserContext.getUserId())
                .orderByDesc(AiRecognitionRecord::getCreateTime, AiRecognitionRecord::getId));
        List<AiRecognitionRecordVO> voList = new ArrayList<>();
        for (AiRecognitionRecord record : records) {
            FoodArchive archive = record.getArchiveId() == null ? null : archiveMapper.selectById(record.getArchiveId());
            List<String> similarityFoods = archive == null ? parseSimilarityFoods(record.getSimilarityFoods()) : findSimilarFoods(archive);
            voList.add(buildRecordVO(record, archive, similarityFoods));
        }
        return voList;
    }

    @Override
    public Long addToArchive(Long recordId) {
        AiRecognitionRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(404, "识别记录不存在");
        }
        if (record.getArchiveId() != null) {
            return record.getArchiveId();
        }
        FoodArchive archive = new FoodArchive();
        archive.setName(firstNonBlank(record.getAiName()));
        archive.setCategoryId(resolveCategoryId(record.getFoodCategory()));
        archive.setRegion(firstNonBlank(record.getRegion(), "待补充地区"));
        archive.setIsHeritage(record.getIsHeritage() == null ? 1 : record.getIsHeritage());
        archive.setIntro(firstNonBlank(record.getIntro(), record.getDescription(), "该美食由 AI 识别生成，等待进一步完善档案内容。"));
        archive.setHistory(firstNonBlank(record.getHistory(), "待补充传承历史。"));
        archive.setIngredients(firstNonBlank(record.getIngredients(), "待补充主要用料。"));
        archive.setCustom(firstNonBlank(record.getCustom(), "待补充民俗文化。"));
        archive.setProcessText(firstNonBlank(record.getProcessText(), "待补充制作工艺。"));
        archive.setCoverImage(record.getImageUrl());
        archive.setViewCount(0);
        archiveMapper.insert(archive);
        record.setArchiveId(archive.getId());
        recordMapper.updateById(record);
        return archive.getId();
    }

    private FoodArchive findMatchedArchive(String aiName) {
        if (aiName == null || aiName.isBlank()) {
            return null;
        }
        List<FoodArchive> list = archiveMapper.selectList(new LambdaQueryWrapper<FoodArchive>()
                .like(FoodArchive::getName, aiName)
                .orderByDesc(FoodArchive::getIsHeritage)
                .orderByDesc(FoodArchive::getViewCount)
                .last("limit 3"));
        return list.isEmpty() ? null : list.get(0);
    }

    private AiRecognitionRecordVO buildRecordVO(AiRecognitionRecord record, FoodArchive archive, List<String> similarityFoods) {
        AiRecognitionRecordVO vo = new AiRecognitionRecordVO();
        vo.setRecordId(record.getId());
        vo.setImageUrl(record.getImageUrl());
        vo.setAiName(record.getAiName());
        vo.setConfidence(record.getConfidence());
        vo.setArchiveId(record.getArchiveId());
        vo.setCreateTime(record.getCreateTime());
        vo.setDescription(record.getDescription());
        if (archive != null) {
            vo.setFoodName(archive.getName());
            vo.setRegion(archive.getRegion());
            vo.setIntro(archive.getIntro());
            vo.setHistory(archive.getHistory());
            vo.setIngredients(archive.getIngredients());
            vo.setCustom(archive.getCustom());
            vo.setProcessText(archive.getProcessText());
            vo.setIsHeritage(archive.getIsHeritage());
            FoodCategory category = categoryMapper.selectById(archive.getCategoryId());
            vo.setFoodCategory(category == null ? null : category.getName());
        } else {
            vo.setFoodName(record.getAiName());
            vo.setFoodCategory(record.getFoodCategory());
            vo.setRegion(record.getRegion());
            vo.setIsHeritage(record.getIsHeritage());
            vo.setIntro(record.getIntro());
            vo.setHistory(record.getHistory());
            vo.setIngredients(record.getIngredients());
            vo.setCustom(record.getCustom());
            vo.setProcessText(record.getProcessText());
        }
        vo.setSimilarityFoods(similarityFoods == null || similarityFoods.isEmpty()
                ? Collections.singletonList(record.getAiName())
                : similarityFoods);
        return vo;
    }

    private List<String> findSimilarFoods(FoodArchive archive) {
        return archiveMapper.selectList(new LambdaQueryWrapper<FoodArchive>()
                        .eq(FoodArchive::getCategoryId, archive.getCategoryId())
                        .ne(FoodArchive::getId, archive.getId())
                        .last("limit 3"))
                .stream()
                .map(FoodArchive::getName)
                .toList();
    }

    private String joinSimilarityFoods(List<String> similarityFoods) {
        if (similarityFoods == null || similarityFoods.isEmpty()) {
            return null;
        }
        return String.join("||", similarityFoods);
    }

    private List<String> parseSimilarityFoods(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        return List.of(text.split("\\|\\|")).stream()
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }

    private Long resolveCategoryId(String categoryName) {
        List<FoodCategory> categories = categoryMapper.selectList(new LambdaQueryWrapper<FoodCategory>()
                .orderByAsc(FoodCategory::getSort)
                .orderByAsc(FoodCategory::getId));
        if (categories.isEmpty()) {
            throw new BusinessException(500, "分类数据不存在");
        }
        if (categoryName != null && !categoryName.isBlank()) {
            for (FoodCategory category : categories) {
                if (Objects.equals(category.getName(), categoryName)
                        || categoryName.contains(category.getName())
                        || category.getName().contains(categoryName)) {
                    return category.getId();
                }
            }
            FoodCategory newCategory = new FoodCategory();
            newCategory.setName(categoryName);
            Integer maxSort = categories.stream()
                    .map(FoodCategory::getSort)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            newCategory.setSort(maxSort + 1);
            categoryMapper.insert(newCategory);
            return newCategory.getId();
        }
        return categories.stream()
                .filter(category -> "非遗名吃".equals(category.getName()))
                .map(FoodCategory::getId)
                .findFirst()
                .orElse(categories.get(0).getId());
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
