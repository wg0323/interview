package com.javainterview.category.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.javainterview.category.constant.CategoryScope;
import com.javainterview.category.constant.CategoryStatus;
import com.javainterview.category.converter.CategoryConverter;
import com.javainterview.category.dto.CategorySaveDTO;
import com.javainterview.category.entity.Category;
import com.javainterview.category.mapper.CategoryMapper;
import com.javainterview.category.service.CategoryService;
import com.javainterview.category.vo.AdminCategoryVO;
import com.javainterview.category.vo.AppCategoryVO;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;
import com.javainterview.question.constant.QuestionStatus;
import com.javainterview.question.dto.CategoryQuestionCountDTO;
import com.javainterview.question.entity.Question;
import com.javainterview.question.mapper.QuestionMapper;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 分类业务实现。
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category>
        implements CategoryService {

    private static final int HOME_CATEGORY_SIZE = 6;

    private final QuestionMapper questionMapper;

    @Override
    public List<AppCategoryVO> listApp(String scope) {
        String resolvedScope = StringUtils.hasText(scope) ? scope.trim() : CategoryScope.HOME;
        List<Category> categories;
        if (CategoryScope.HOME.equals(resolvedScope)) {
            categories = lambdaQuery()
                    .eq(Category::getStatus, CategoryStatus.ONLINE)
                    .orderByAsc(Category::getSort)
                    .orderByAsc(Category::getId)
                    .list();
            categories = categories.size() > HOME_CATEGORY_SIZE
                    ? categories.subList(0, HOME_CATEGORY_SIZE)
                    : categories;
        } else if (CategoryScope.ALL.equals(resolvedScope)) {
            categories = lambdaQuery()
                    .in(Category::getStatus, CategoryStatus.ONLINE, CategoryStatus.UPCOMING)
                    .orderByAsc(Category::getSort)
                    .orderByAsc(Category::getId)
                    .list();
        } else {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "scope 取值为 home 或 all");
        }
        return CategoryConverter.toAppVOList(categories);
    }

    @Override
    public List<AdminCategoryVO> listAdmin() {
        List<Category> categories = lambdaQuery()
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId)
                .list();
        Map<Long, Integer> counts = questionMapper.countPublishedByCategory().stream()
                .collect(Collectors.toMap(CategoryQuestionCountDTO::getCategoryId,
                        CategoryQuestionCountDTO::getQuestionCount));
        return categories.stream()
                .map(category -> CategoryConverter.toAdminVO(category,
                        counts.getOrDefault(category.getId(), 0)))
                .toList();
    }

    @Override
    public AdminCategoryVO create(CategorySaveDTO dto) {
        String name = dto.getName().trim();
        ensureNameAvailable(name, null);
        Category category = CategoryConverter.toEntity(dto);
        category.setName(name);
        category.setDescription(nullToEmpty(dto.getDescription()));
        category.setImageUrl(nullToEmpty(dto.getImageUrl()));
        try {
            save(category);
        } catch (DuplicateKeyException exception) {
            throw new BizException(ErrorCode.CONFLICT.getCode(), "分类名称已存在");
        }
        Category created = getById(category.getId());
        return CategoryConverter.toAdminVO(created != null ? created : category, 0);
    }

    @Override
    public AdminCategoryVO update(Long id, CategorySaveDTO dto) {
        Category existing = getRequired(id);
        String name = dto.getName().trim();
        ensureNameAvailable(name, id);
        Category category = CategoryConverter.toEntity(dto);
        category.setId(id);
        category.setName(name);
        category.setDescription(nullToEmpty(dto.getDescription()));
        category.setImageUrl(nullToEmpty(dto.getImageUrl()));
        try {
            updateById(category);
        } catch (DuplicateKeyException exception) {
            throw new BizException(ErrorCode.CONFLICT.getCode(), "分类名称已存在");
        }
        Category refreshed = getById(id);
        return CategoryConverter.toAdminVO(refreshed != null ? refreshed : existing,
                countPublished(id));
    }

    @Override
    public void delete(Long id) {
        getRequired(id);
        Long questionCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                .eq(Question::getCategoryId, id));
        if (questionCount != null && questionCount > 0) {
            throw new BizException(ErrorCode.CONFLICT.getCode(),
                    "分类下存在题目，请先迁移题目后再删除");
        }
        baseMapper.physicalDeleteById(id);
    }

    @Override
    public Category getRequired(Long id) {
        Category category = id == null ? null : getById(id);
        if (category == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "分类不存在");
        }
        return category;
    }

    private void ensureNameAvailable(String name, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BizException(ErrorCode.CONFLICT.getCode(), "分类名称已存在");
        }
    }

    private int countPublished(Long categoryId) {
        Long count = questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                .eq(Question::getCategoryId, categoryId)
                .eq(Question::getStatus, QuestionStatus.PUBLISHED));
        return count == null ? 0 : count.intValue();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
