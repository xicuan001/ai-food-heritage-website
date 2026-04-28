package com.example.aifoodheritage.service;

import com.example.aifoodheritage.common.PageResult;
import com.example.aifoodheritage.dto.archive.ArchiveQueryDTO;
import com.example.aifoodheritage.dto.archive.ArchiveSaveDTO;
import com.example.aifoodheritage.entity.FoodArchive;
import com.example.aifoodheritage.vo.archive.FoodArchiveDetailVO;
import com.example.aifoodheritage.vo.archive.FoodArchiveVO;

public interface ArchiveService {

    PageResult<FoodArchiveVO> pageList(ArchiveQueryDTO dto);

    FoodArchiveDetailVO detail(Long id);

    void save(ArchiveSaveDTO dto);

    void delete(Long id);

    void favorite(Long archiveId);

    void unfavorite(Long archiveId);

    FoodArchive findBestMatchByName(String aiName);
}
