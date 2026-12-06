package com.javainterview.paper.utils;

import com.javainterview.question.entity.Question;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 题单抽题算法：纯函数，不依赖 Spring，便于单测。
 *
 * <p>数量不小于有题分类数时每个分类先取 1 题、余量轮询；数量小于分类数时随机取相应数量分类各 1 题；
 * 总题量不足时取全部并标记 shortage；任一所选分类未被覆盖时 fullCategoryCoverage 为 false。
 */
public final class PaperAllocator {

    private PaperAllocator() {
    }

    public record PaperAllocation(List<Question> questions, boolean fullCategoryCoverage,
                                  boolean shortage) {
    }

    public static PaperAllocation allocate(Map<Long, List<Question>> questionsByCategory,
                                           List<Long> selectedCategoryIds,
                                           int count,
                                           Random random) {
        List<Long> available = selectedCategoryIds.stream()
                .filter(id -> !questionsByCategory.getOrDefault(id, List.of()).isEmpty())
                .toList();
        boolean fullCoverage = available.size() == selectedCategoryIds.size();
        int total = available.stream()
                .mapToInt(id -> questionsByCategory.get(id).size())
                .sum();
        boolean shortage = total < count;
        int target = Math.min(count, total);
        if (target == 0) {
            return new PaperAllocation(List.of(), false, true);
        }

        Map<Long, Deque<Question>> queues = new LinkedHashMap<>();
        for (Long id : available) {
            List<Question> shuffled = new ArrayList<>(questionsByCategory.get(id));
            Collections.shuffle(shuffled, random);
            queues.put(id, new ArrayDeque<>(shuffled));
        }

        List<Question> picked = new ArrayList<>(target);
        if (target < available.size()) {
            List<Long> categories = new ArrayList<>(available);
            Collections.shuffle(categories, random);
            for (int i = 0; i < target; i++) {
                picked.add(queues.get(categories.get(i)).poll());
            }
            fullCoverage = false;
        } else {
            for (Long id : available) {
                picked.add(queues.get(id).poll());
            }
            List<Long> order = new ArrayList<>(available);
            Collections.shuffle(order, random);
            int remaining = target - picked.size();
            while (remaining > 0) {
                boolean added = false;
                for (Long id : order) {
                    if (remaining == 0) {
                        break;
                    }
                    Question question = queues.get(id).poll();
                    if (question != null) {
                        picked.add(question);
                        remaining--;
                        added = true;
                    }
                }
                if (!added) {
                    break;
                }
            }
        }
        return new PaperAllocation(List.copyOf(picked), fullCoverage, shortage);
    }
}
