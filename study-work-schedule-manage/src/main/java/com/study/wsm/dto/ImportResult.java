package com.study.wsm.dto;

import java.util.List;

/**
 * Excel 导入结果：created 为新增、updated 为更新、skipped 为内容无变化、failed 为失败明细。
 */
public record ImportResult(
        int totalRows,
        int created,
        int updated,
        int skipped,
        List<ImportFailure> failed) {

    public record ImportFailure(int row, String projectCode, String message) {
    }
}
