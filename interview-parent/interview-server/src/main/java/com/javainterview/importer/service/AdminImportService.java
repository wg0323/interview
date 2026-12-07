package com.javainterview.importer.service;

import com.javainterview.importer.vo.ImportCommitVO;
import com.javainterview.importer.vo.ImportPreviewVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 后台题库导入：Markdown 预览与提交。
 */
public interface AdminImportService {

    ImportPreviewVO preview(MultipartFile file);

    ImportCommitVO commit(MultipartFile file, Long adminId, String ip);
}
