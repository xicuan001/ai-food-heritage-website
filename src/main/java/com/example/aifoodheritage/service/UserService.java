package com.example.aifoodheritage.service;

import com.example.aifoodheritage.dto.user.UserProfileUpdateDTO;
import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import com.example.aifoodheritage.vo.user.FavoriteVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;

import java.util.List;

public interface UserService {

    UserInfoVO updateProfile(UserProfileUpdateDTO dto);

    List<FavoriteVO> getMyFavorites();

    List<AiRecognitionRecordVO> getMyRecognitionRecords();
}
