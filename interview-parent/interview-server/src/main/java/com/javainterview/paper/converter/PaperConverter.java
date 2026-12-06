package com.javainterview.paper.converter;

import com.javainterview.paper.entity.Paper;
import com.javainterview.paper.entity.PaperItem;
import com.javainterview.paper.vo.PaperItemVO;
import com.javainterview.paper.vo.PaperVO;
import java.util.List;
import java.util.Set;

/**
 * 题单对象转换：条目字段来自快照，显式映射避免错位。
 */
public final class PaperConverter {

    private PaperConverter() {
    }

    public static PaperVO toVO(Paper paper, List<PaperItem> items, List<Long> categoryIds,
                               Boolean fullCategoryCoverage, Boolean shortage,
                               Set<Long> offlineQuestionIds) {
        PaperVO vo = new PaperVO();
        vo.setId(paper.getId());
        vo.setCategoryIds(categoryIds);
        vo.setItemCount(paper.getItemCount());
        vo.setHasFullCategoryCoverage(fullCategoryCoverage);
        vo.setShortage(shortage);
        vo.setCreateTime(paper.getCreateTime());
        vo.setItems(items.stream()
                .map(item -> toItemVO(item, offlineQuestionIds.contains(item.getQuestionId())))
                .toList());
        return vo;
    }

    private static PaperItemVO toItemVO(PaperItem item, boolean offline) {
        PaperItemVO vo = new PaperItemVO();
        vo.setQuestionId(item.getQuestionId());
        vo.setTitle(item.getTitleSnapshot());
        vo.setCategoryName(item.getCategoryNameSnapshot());
        vo.setDifficulty(item.getDifficultySnapshot());
        vo.setSort(item.getSort());
        vo.setOffline(offline);
        return vo;
    }
}
