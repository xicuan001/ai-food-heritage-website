package com.example.aifoodheritage.service;

import com.example.aifoodheritage.vo.admin.AdminOverviewVO;
import com.example.aifoodheritage.vo.admin.AdminRecognitionVO;
import com.example.aifoodheritage.vo.admin.AdminUserVO;

import java.util.List;

public interface AdminService {

    AdminOverviewVO overview();

    List<AdminRecognitionVO> recognitionList();

    List<AdminUserVO> userList();
}
