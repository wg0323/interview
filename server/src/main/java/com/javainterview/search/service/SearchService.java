package com.javainterview.search.service;

import com.javainterview.common.response.PageResult;
import com.javainterview.search.vo.SearchExperienceItemVO;
import com.javainterview.search.vo.SearchQuestionItemVO;

/**
 * C 端搜索业务。
 */
public interface SearchService {

    PageResult<SearchQuestionItemVO> searchQuestions(String keyword, Integer pageNo, Integer pageSize);

    PageResult<SearchExperienceItemVO> searchExperiences(String keyword, Integer pageNo,
                                                         Integer pageSize);
}
