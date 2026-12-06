package com.javainterview.category.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.category.dto.CategorySaveDTO;
import com.javainterview.category.entity.Category;
import com.javainterview.category.vo.AdminCategoryVO;
import com.javainterview.category.vo.AppCategoryVO;
import java.util.List;

/**
 * 分类业务。
 */
public interface CategoryService extends IService<Category> {

    /**
     * C 端分类列表，home 取前 6 个上线分类，all 返回上线与即将上线分类。
     */
    List<AppCategoryVO> listApp(String scope);

    /**
     * 后台分类列表，含已发布题量。
     */
    List<AdminCategoryVO> listAdmin();

    AdminCategoryVO create(CategorySaveDTO dto);

    AdminCategoryVO update(Long id, CategorySaveDTO dto);

    void delete(Long id);

    Category getRequired(Long id);
}
