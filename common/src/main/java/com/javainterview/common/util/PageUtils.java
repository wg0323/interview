package com.javainterview.common.util;

import com.javainterview.common.constant.PageConstant;
import com.javainterview.common.exception.BizException;
import com.javainterview.common.exception.ErrorCode;

/**
 * 分页参数校验，页码从 1 开始，单页上限 50。
 */
public final class PageUtils {

    private PageUtils() {
    }

    public static int resolvePageNo(Integer pageNo) {
        if (pageNo == null) {
            return PageConstant.DEFAULT_PAGE_NO;
        }
        if (pageNo < 1) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "页码需大于等于 1");
        }
        return pageNo;
    }

    public static int resolvePageSize(Integer pageSize) {
        if (pageSize == null) {
            return PageConstant.DEFAULT_PAGE_SIZE;
        }
        if (pageSize < 1 || pageSize > PageConstant.MAX_PAGE_SIZE) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(),
                    "每页条数需在 1~" + PageConstant.MAX_PAGE_SIZE + " 之间");
        }
        return pageSize;
    }
}
