package com.javainterview.report.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.javainterview.common.response.PageResult;
import com.javainterview.report.dto.AdminReportQueryDTO;
import com.javainterview.report.dto.ReportCreateDTO;
import com.javainterview.report.dto.ReportHandleDTO;
import com.javainterview.report.entity.Report;
import com.javainterview.report.vo.ReportItemVO;

/**
 * 举报业务：提交（含严重类型自动隐藏）、后台处置与处罚。
 */
public interface ReportService extends IService<Report> {

    Long create(ReportCreateDTO dto, Long reporterId);

    PageResult<ReportItemVO> pageAdmin(AdminReportQueryDTO query);

    void handle(Long id, ReportHandleDTO dto, Long adminId, String ip);
}
