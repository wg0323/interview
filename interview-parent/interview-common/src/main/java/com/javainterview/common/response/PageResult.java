package com.javainterview.common.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 分页响应体，页码从 1 开始。
 */
@Schema(description = "分页响应体")
@Data
public class PageResult<T> {

    @Schema(description = "总记录数", example = "284")
    private int total;

    @Schema(description = "当前页码，从 1 开始", example = "1")
    private int pageNo;

    @Schema(description = "每页条数，最大 50", example = "10")
    private int pageSize;

    @Schema(description = "当前页数据")
    private List<T> records;

    public static <T> PageResult<T> of(int total, int pageNo, int pageSize, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setPageNo(pageNo);
        result.setPageSize(pageSize);
        result.setRecords(records);
        return result;
    }
}
