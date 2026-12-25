package com.study.wsm.service;

import com.study.wsm.config.AppProperties;
import com.study.wsm.dto.ImportResult;
import com.study.wsm.entity.MemberEntity;
import com.study.wsm.entity.ProjectEntity;
import com.study.wsm.repository.MemberRepository;
import com.study.wsm.repository.ProjectRepository;
import com.study.wsm.support.MemberNames;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Excel 项目台账导入：按「项目编号」幂等 upsert，重复导入不会产生脏数据。
 * 同时提供模板下载，模板列与解析列保持一致。
 */
@Service
public class ExcelImportService {

    private static final Logger log = LoggerFactory.getLogger(ExcelImportService.class);

    static final String COL_CODE = "项目编号";
    static final String COL_NAME = "项目名称";
    static final String COL_TYPE = "项目类型";
    static final String COL_OWNER = "负责人";
    static final String COL_PLAN_START = "计划开始";
    static final String COL_PLAN_END = "计划结束";
    static final String COL_STAGE = "阶段";
    static final String COL_STATUS = "状态";
    static final String COL_MEMBERS = "成员";
    static final String COL_ESTIMATE = "预估工时";
    static final String COL_REMARK = "备注";

    private static final List<String> HEADERS = List.of(
            COL_CODE, COL_NAME, COL_TYPE, COL_OWNER, COL_PLAN_START, COL_PLAN_END,
            COL_STAGE, COL_STATUS, COL_MEMBERS, COL_ESTIMATE, COL_REMARK);

    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;
    private final AppProperties appProperties;

    public ExcelImportService(ProjectRepository projectRepository,
                              MemberRepository memberRepository,
                              AppProperties appProperties) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.appProperties = appProperties;
    }

    @Transactional
    public ImportResult importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请选择要导入的 Excel 文件");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!filename.endsWith(".xlsx") && !filename.endsWith(".xls")) {
            throw new IllegalArgumentException("仅支持 .xlsx / .xls 格式");
        }

        int created = 0;
        int updated = 0;
        int skipped = 0;
        int totalRows = 0;
        List<ImportResult.ImportFailure> failures = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = resolveSheet(workbook);
            Map<String, Integer> headerIndex = resolveHeader(sheet.getRow(sheet.getFirstRowNum()));
            int lastRow = Math.min(sheet.getLastRowNum(), appProperties.getImportSettings().getMaxRows());

            for (int rowIndex = sheet.getFirstRowNum() + 1; rowIndex <= lastRow; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (isBlankRow(row)) {
                    continue;
                }
                totalRows++;
                int displayRow = rowIndex + 1;
                try {
                    RowData data = parseRow(row, headerIndex);
                    if (!StringUtils.hasText(data.code())) {
                        failures.add(new ImportResult.ImportFailure(displayRow, null, "项目编号为空"));
                        continue;
                    }
                    if (!StringUtils.hasText(data.name())) {
                        failures.add(new ImportResult.ImportFailure(displayRow, data.code(), "项目名称为空"));
                        continue;
                    }
                    Optional<ProjectEntity> existing = projectRepository.findByCode(data.code());
                    ProjectEntity entity = existing.orElseGet(ProjectEntity::new);
                    String before = fingerprint(entity);
                    apply(entity, data);
                    String after = fingerprint(entity);
                    projectRepository.save(entity);
                    ensureMembers(entity);

                    if (existing.isEmpty()) {
                        created++;
                    } else if (before.equals(after)) {
                        skipped++;
                    } else {
                        updated++;
                    }
                } catch (RuntimeException e) {
                    failures.add(new ImportResult.ImportFailure(displayRow, null, "解析失败：" + e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取 Excel 失败：" + e.getMessage(), e);
        }

        log.info("Excel 导入完成：总行数 {}，新增 {}，更新 {}，无变化 {}，失败 {}",
                totalRows, created, updated, skipped, failures.size());
        return new ImportResult(totalRows, created, updated, skipped, failures);
    }

    /** 生成导入模板（含表头、示例行与填写说明） */
    public byte[] buildTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(appProperties.getImportSettings().getSheetName());
            CellStyle headerStyle = headerStyle(workbook);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < HEADERS.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS.get(i));
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 18 * 256);
            }
            Row sample = sheet.createRow(1);
            String[] sampleValues = {"PRJ-2026-101", "示例：智能排班系统二期", "自研产品", "张伟",
                    "2026-12-01", "2027-03-31", "开发中", "进行中", "张伟,李娜,王强", "320", "示例行，导入前请删除"};
            for (int i = 0; i < sampleValues.length; i++) {
                sample.createCell(i).setCellValue(sampleValues[i]);
            }

            Sheet notes = workbook.createSheet("填写说明");
            String[] noteLines = {
                    "1. 项目编号为唯一键，重复导入时按编号更新，不会重复新增。",
                    "2. 计划开始 / 计划结束 支持 yyyy-MM-dd 或 Excel 日期格式。",
                    "3. 成员多个用逗号分隔，人员不存在时自动建档，周可用工时可后续在配置中调整。",
                    "4. 状态建议填写：进行中 / 有风险 / 已延期 / 已完成 / 已暂停。",
                    "5. 预估工时单位为小时，仅填数字。",
                    "6. 工作项进度与工时来自 OpenProject 同步，Excel 只维护项目台账字段。"
            };
            for (int i = 0; i < noteLines.length; i++) {
                notes.createRow(i).createCell(0).setCellValue(noteLines[i]);
            }
            notes.setColumnWidth(0, 90 * 256);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("生成模板失败：" + e.getMessage(), e);
        }
    }

    private Sheet resolveSheet(Workbook workbook) {
        Sheet sheet = workbook.getSheet(appProperties.getImportSettings().getSheetName());
        if (sheet == null) {
            sheet = workbook.getSheetAt(0);
        }
        if (sheet == null || sheet.getPhysicalNumberOfRows() == 0) {
            throw new IllegalArgumentException("Excel 中没有可解析的数据");
        }
        return sheet;
    }

    private Map<String, Integer> resolveHeader(Row headerRow) {
        if (headerRow == null) {
            throw new IllegalArgumentException("Excel 缺少表头行");
        }
        Map<String, Integer> headerIndex = new HashMap<>();
        for (Cell cell : headerRow) {
            String header = text(cell);
            if (StringUtils.hasText(header)) {
                headerIndex.put(header, cell.getColumnIndex());
            }
        }
        List<String> missing = new ArrayList<>();
        for (String required : List.of(COL_CODE, COL_NAME)) {
            if (!headerIndex.containsKey(required)) {
                missing.add(required);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Excel 缺少必需列：" + String.join("、", missing)
                    + "，请先下载模板");
        }
        return headerIndex;
    }

    private RowData parseRow(Row row, Map<String, Integer> headerIndex) {
        return new RowData(
                text(cell(row, headerIndex.get(COL_CODE))),
                text(cell(row, headerIndex.get(COL_NAME))),
                text(cell(row, headerIndex.get(COL_TYPE))),
                text(cell(row, headerIndex.get(COL_OWNER))),
                date(cell(row, headerIndex.get(COL_PLAN_START))),
                date(cell(row, headerIndex.get(COL_PLAN_END))),
                text(cell(row, headerIndex.get(COL_STAGE))),
                text(cell(row, headerIndex.get(COL_STATUS))),
                text(cell(row, headerIndex.get(COL_MEMBERS))),
                number(cell(row, headerIndex.get(COL_ESTIMATE))),
                text(cell(row, headerIndex.get(COL_REMARK))));
    }

    private void apply(ProjectEntity entity, RowData data) {
        entity.setCode(data.code());
        entity.setName(data.name());
        entity.setProjectType(data.projectType());
        entity.setOwner(data.owner());
        entity.setPlanStart(data.planStart());
        entity.setPlanEnd(data.planEnd());
        entity.setStage(data.stage());
        entity.setStatus(StringUtils.hasText(data.status()) ? data.status() : "进行中");
        entity.setMembers(data.members());
        entity.setPlannedHours(data.plannedHours());
        entity.setDescription(data.description());
        entity.setSource("IMPORT");
        entity.setUpdatedAt(LocalDateTime.now());
    }

    private void ensureMembers(ProjectEntity project) {
        List<String> names = new ArrayList<>(MemberNames.split(project.getMembers()));
        if (StringUtils.hasText(project.getOwner()) && !names.contains(project.getOwner())) {
            names.add(project.getOwner());
        }
        for (String name : names) {
            MemberEntity member = memberRepository.findByName(name).orElseGet(MemberEntity::new);
            member.setName(name);
            if (member.getWeeklyCapacityHours() == null) {
                member.setWeeklyCapacityHours(appProperties.getWeeklyCapacityHours());
            }
            memberRepository.save(member);
        }
    }

    private String fingerprint(ProjectEntity entity) {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("code", entity.getCode());
        values.put("name", entity.getName());
        values.put("projectType", entity.getProjectType());
        values.put("owner", entity.getOwner());
        values.put("planStart", entity.getPlanStart());
        values.put("planEnd", entity.getPlanEnd());
        values.put("stage", entity.getStage());
        values.put("status", entity.getStatus());
        values.put("members", entity.getMembers());
        values.put("plannedHours", entity.getPlannedHours());
        values.put("description", entity.getDescription());
        return values.toString();
    }

    private Cell cell(Row row, Integer columnIndex) {
        return columnIndex == null || row == null ? null : row.getCell(columnIndex);
    }

    private boolean isBlankRow(Row row) {
        if (row == null) {
            return true;
        }
        for (Cell cell : row) {
            if (StringUtils.hasText(text(cell))) {
                return false;
            }
        }
        return true;
    }

    private String text(Cell cell) {
        if (cell == null) {
            return null;
        }
        CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
        String value;
        switch (type) {
            case STRING -> value = cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    value = cell.getLocalDateTimeCellValue().toLocalDate().toString();
                } else {
                    double numeric = cell.getNumericCellValue();
                    value = numeric == Math.floor(numeric)
                            ? String.valueOf((long) numeric) : String.valueOf(numeric);
                }
            }
            case BOOLEAN -> value = String.valueOf(cell.getBooleanCellValue());
            default -> value = null;
        }
        return value == null ? null : value.trim();
    }

    private LocalDate date(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        String raw = text(cell);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String normalized = raw.replace('/', '-').replace('.', '-');
        try {
            return LocalDate.parse(normalized);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("日期格式不正确：" + raw + "（应为 yyyy-MM-dd）");
        }
    }

    private Double number(Cell cell) {
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        String raw = text(cell);
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        try {
            return Double.parseDouble(raw);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("预估工时必须为数字：" + raw);
        }
    }

    private CellStyle headerStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private record RowData(String code, String name, String projectType, String owner,
                           LocalDate planStart, LocalDate planEnd, String stage, String status,
                           String members, Double plannedHours, String description) {
    }
}
