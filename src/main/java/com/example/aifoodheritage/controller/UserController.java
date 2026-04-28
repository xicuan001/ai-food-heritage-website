package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.dto.user.UserProfileUpdateDTO;
import com.example.aifoodheritage.service.UserService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.ai.AiRecognitionRecordVO;
import com.example.aifoodheritage.vo.user.FavoriteVO;
import com.example.aifoodheritage.vo.user.UserInfoVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/profile")
    public ApiResponse<UserInfoVO> updateProfile(@RequestBody UserProfileUpdateDTO dto) {
        AuthUtils.requireLogin();
        return ApiResponse.success("修改成功", userService.updateProfile(dto));
    }

    @GetMapping("/favorites")
    public ApiResponse<List<FavoriteVO>> myFavorites() {
        AuthUtils.requireLogin();
        return ApiResponse.success(userService.getMyFavorites());
    }

    @GetMapping("/recognitions")
    public ApiResponse<List<AiRecognitionRecordVO>> myRecognitions() {
        AuthUtils.requireLogin();
        return ApiResponse.success(userService.getMyRecognitionRecords());
    }
}
