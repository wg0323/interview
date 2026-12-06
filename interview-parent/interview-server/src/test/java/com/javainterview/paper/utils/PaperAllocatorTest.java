package com.javainterview.paper.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.javainterview.paper.utils.PaperAllocator.PaperAllocation;
import com.javainterview.question.entity.Question;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * 题单抽题算法：覆盖分支、题量不足与去重。
 */
class PaperAllocatorTest {

    private static final Random RANDOM = new Random(42);

    @Test
    void should_pick_each_category_once_when_count_not_less_than_category_size() {
        Map<Long, List<Question>> grouped = Map.of(
                1L, questions(1L, 3),
                2L, questions(2L, 3));

        PaperAllocation allocation = PaperAllocator.allocate(
                grouped, List.of(1L, 2L), 5, new Random(42));

        assertEquals(5, allocation.questions().size());
        assertEquals(Set.of(1L, 2L), categoriesOf(allocation.questions()));
        assertTrue(allocation.fullCategoryCoverage());
        assertFalse(allocation.shortage());
    }

    @Test
    void should_pick_exactly_count_categories_when_count_less_than_category_size() {
        Map<Long, List<Question>> grouped = Map.of(
                1L, questions(1L, 2),
                2L, questions(2L, 2),
                3L, questions(3L, 2));

        PaperAllocation allocation = PaperAllocator.allocate(
                grouped, List.of(1L, 2L, 3L), 2, new Random(42));

        assertEquals(2, allocation.questions().size());
        assertEquals(2, categoriesOf(allocation.questions()).size());
        assertFalse(allocation.fullCategoryCoverage());
        assertFalse(allocation.shortage());
    }

    @Test
    void should_return_all_and_mark_shortage_when_total_insufficient() {
        Map<Long, List<Question>> grouped = Map.of(1L, questions(1L, 3));

        PaperAllocation allocation = PaperAllocator.allocate(
                grouped, List.of(1L), 5, new Random(42));

        assertEquals(3, allocation.questions().size());
        assertTrue(allocation.shortage());
        assertTrue(allocation.fullCategoryCoverage());
    }

    @Test
    void should_mark_incomplete_when_selected_category_has_no_question() {
        Map<Long, List<Question>> grouped = Map.of(1L, questions(1L, 5));

        PaperAllocation allocation = PaperAllocator.allocate(
                grouped, List.of(1L, 2L), 5, new Random(42));

        assertEquals(5, allocation.questions().size());
        assertEquals(Set.of(1L), categoriesOf(allocation.questions()));
        assertFalse(allocation.fullCategoryCoverage());
        assertFalse(allocation.shortage());
    }

    @Test
    void should_not_duplicate_questions_when_allocating() {
        Map<Long, List<Question>> grouped = Map.of(
                1L, questions(1L, 2),
                2L, questions(2L, 2));

        PaperAllocation allocation = PaperAllocator.allocate(
                grouped, List.of(1L, 2L), 20, RANDOM);

        long distinct = allocation.questions().stream().map(Question::getId).distinct().count();
        assertEquals(allocation.questions().size(), distinct);
        assertEquals(4, allocation.questions().size());
        assertTrue(allocation.shortage());
    }

    @Test
    void should_return_empty_when_no_category_has_question() {
        PaperAllocation allocation = PaperAllocator.allocate(
                Map.of(), List.of(1L), 5, new Random(42));

        assertTrue(allocation.questions().isEmpty());
        assertFalse(allocation.fullCategoryCoverage());
        assertTrue(allocation.shortage());
    }

    private List<Question> questions(Long categoryId, int size) {
        List<Question> questions = new ArrayList<>(size);
        for (int index = 1; index <= size; index++) {
            Question question = new Question();
            question.setId(categoryId * 100 + index);
            question.setCategoryId(categoryId);
            question.setTitle("题目" + categoryId + "-" + index);
            question.setDifficulty(2);
            questions.add(question);
        }
        return questions;
    }

    private Set<Long> categoriesOf(List<Question> questions) {
        return questions.stream().map(Question::getCategoryId).collect(Collectors.toSet());
    }
}
