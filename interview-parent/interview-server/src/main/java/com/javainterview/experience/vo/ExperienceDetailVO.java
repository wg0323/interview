package com.javainterview.experience.vo;

import com.javainterview.question.vo.TagVO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 面经详情，正文纯文本；匿名公司已在 company 字段替换为「匿名」。
 */
@Schema(description = "面经详情")
@Data
@EqualsAndHashCode(callSuper = true)
public class ExperienceDetailVO extends ExperienceListItemVO {

    @Schema(description = "面经正文", example = "一面问了 HashMap 扩容和线程池参数……")
    private String content;

    @Schema(description = "标签")
    private List<TagVO> tags;

    @Schema(description = "引用题目")
    private List<ExperienceQuestionVO> questions;

    @Schema(description = "当前用户是否已点赞", example = "false")
    private Boolean liked;

    @Schema(description = "是否本人发布", example = "false")
    private Boolean own;
}
