package com.example.aifoodheritage.service;

import com.example.aifoodheritage.dto.comment.ShopCommentSaveDTO;
import com.example.aifoodheritage.vo.shop.ShopCommentVO;

import java.util.List;

public interface ShopCommentService {

    void addComment(ShopCommentSaveDTO dto);

    List<ShopCommentVO> listByShopId(Long shopId);

    List<ShopCommentVO> listAll();

    void delete(Long id);
}
