package com.javainterview.experience.vo;

import com.javainterview.question.vo.TagVO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台面经详情，含真实公司、正文、标签、引用题与补充题。
 */
@Schema(description = "后台面经详情")
@Data
@EqualsAndHashCode(callSuper = true)
public class AdminExperienceDetailVO extends AdminExperienceListItemVO {

    @Schema(description = "面经正文", example = "一面问了 HashMap 扩容和线程池参数……")
    private String content;

    @Schema(description = "标签")
    private List<TagVO> tags;

    @Schema(description = "引用题目")
    private List<ExperienceQuestionVO> questions;

    @Schema(description = "补充题目")
    private List<AdminSupplementVO> supplements;

    @Schema(description = "驳回原因", example = "正文包含公司机密信息")
    private String rejectReason;

    @Schema(description = "作者手机号后四位，未绑定为空", example = "8000")
    private String phoneLast4;
}
