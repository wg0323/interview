package com.javainterview.report.converter;

import com.javainterview.report.entity.Report;
import com.javainterview.report.vo.ReportItemVO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 举报对象转换，快照截断避免接口体过大。
 */
public final class ReportConverter {

    private static final int SNAPSHOT_MAX_LENGTH = 800;
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ReportConverter() {
    }

    public static ReportItemVO toVO(Report report, String reporterName) {
        ReportItemVO vo = new ReportItemVO();
        vo.setId(report.getId());
        vo.setReporterId(report.getReporterId());
        vo.setReporterName(reporterName == null ? "已注销用户" : reporterName);
        vo.setTargetType(report.getTargetType());
        vo.setTargetId(report.getTargetId());
        vo.setReasonType(report.getReasonType());
        vo.setReasonText(report.getReasonText());
        vo.setSnapshot(truncate(report.getSnapshotJson()));
        vo.setStatus(report.getStatus());
        vo.setHandledBy(report.getHandledBy());
        vo.setHandledTime(timeText(report.getHandledTime()));
        vo.setCreateTime(timeText(report.getCreateTime()));
        return vo;
    }

    public static String timeText(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }

    private static String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= SNAPSHOT_MAX_LENGTH
                ? value : value.substring(0, SNAPSHOT_MAX_LENGTH);
    }
}
