package com.javainterview.category.converter;

import com.javainterview.category.dto.CategorySaveDTO;
import com.javainterview.category.entity.Category;
import com.javainterview.category.vo.AdminCategoryVO;
import com.javainterview.category.vo.AppCategoryVO;
import java.util.List;
import org.springframework.beans.BeanUtils;

/**
 * 分类对象转换。
 */
public final class CategoryConverter {

    private CategoryConverter() {
    }

    public static AppCategoryVO toAppVO(Category category) {
        AppCategoryVO vo = new AppCategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }

    public static List<AppCategoryVO> toAppVOList(List<Category> categories) {
        return categories.stream().map(CategoryConverter::toAppVO).toList();
    }

    public static AdminCategoryVO toAdminVO(Category category, Integer questionCount) {
        AdminCategoryVO vo = new AdminCategoryVO();
        BeanUtils.copyProperties(category, vo);
        vo.setQuestionCount(questionCount);
        return vo;
    }

    public static Category toEntity(CategorySaveDTO dto) {
        Category category = new Category();
        BeanUtils.copyProperties(dto, category);
        return category;
    }
}
