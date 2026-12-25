package com.study.wsm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 薄层业务配置，集中管理所有可能随环境变化的参数（后续可整体迁移到配置中心）。
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** 每人每周标准可用工时，用于负载率计算 */
    private double weeklyCapacityHours = 40;

    /** 允许跨域的来源，多个用逗号分隔 */
    private String corsAllowedOrigins = "*";

    /** 人员负载视图默认展示的周数 */
    private int defaultWorkloadWeeks = 4;

    private ImportSettings importSettings = new ImportSettings();

    public double getWeeklyCapacityHours() {
        return weeklyCapacityHours;
    }

    public void setWeeklyCapacityHours(double weeklyCapacityHours) {
        this.weeklyCapacityHours = weeklyCapacityHours;
    }

    public String getCorsAllowedOrigins() {
        return corsAllowedOrigins;
    }

    public void setCorsAllowedOrigins(String corsAllowedOrigins) {
        this.corsAllowedOrigins = corsAllowedOrigins;
    }

    public int getDefaultWorkloadWeeks() {
        return defaultWorkloadWeeks;
    }

    public void setDefaultWorkloadWeeks(int defaultWorkloadWeeks) {
        this.defaultWorkloadWeeks = defaultWorkloadWeeks;
    }

    public ImportSettings getImportSettings() {
        return importSettings;
    }

    public void setImportSettings(ImportSettings importSettings) {
        this.importSettings = importSettings;
    }

    /** Excel 导入相关配置 */
    public static class ImportSettings {

        /** 模板与导入使用的 sheet 名 */
        private String sheetName = "项目台账";

        /** 单次导入允许的最大数据行数，防止误传超大文件 */
        private int maxRows = 5000;

        public String getSheetName() {
            return sheetName;
        }

        public void setSheetName(String sheetName) {
            this.sheetName = sheetName;
        }

        public int getMaxRows() {
            return maxRows;
        }

        public void setMaxRows(int maxRows) {
            this.maxRows = maxRows;
        }
    }
}
