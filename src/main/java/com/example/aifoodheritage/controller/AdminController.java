package com.example.aifoodheritage.controller;

import com.example.aifoodheritage.common.ApiResponse;
import com.example.aifoodheritage.service.AdminService;
import com.example.aifoodheritage.util.AuthUtils;
import com.example.aifoodheritage.vo.admin.AdminOverviewVO;
import com.example.aifoodheritage.vo.admin.AdminRecognitionVO;
import com.example.aifoodheritage.vo.admin.AdminUserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public ApiResponse<AdminOverviewVO> overview() {
        AuthUtils.requireAdmin();
        return ApiResponse.success(adminService.overview());
    }

    @GetMapping("/recognitions")
    public ApiResponse<List<AdminRecognitionVO>> recognitions() {
        AuthUtils.requireAdmin();
        return ApiResponse.success(adminService.recognitionList());
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserVO>> users() {
        AuthUtils.requireAdmin();
        return ApiResponse.success(adminService.userList());
    }
}
