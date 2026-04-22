package javastart.repair.repairform.service;

import jakarta.servlet.http.HttpServletResponse;
import javastart.repair.repairform.entity.RepairCompanyInfo;
import javastart.repair.repairform.entity.RepairProduct;
import javastart.repair.repairform.entity.RepairRequest;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class RepairExcelService {

    private static final int TEMPLATE_PRODUCT_ROW_INDEX = 10;
    private static final int MAX_PRODUCTS_PER_PAGE = 10;

    public void writeExcel(RepairRequest request, RepairCompanyInfo companyInfo, HttpServletResponse response) throws Exception {
        Resource resource = resolveTemplateResource();

        try (InputStream is = resource.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            if (companyInfo != null) {
                setCell(sheet, 5, 2, companyInfo.getCompanyName());
                setCell(sheet, 5, 4, companyInfo.getRequesterName());
                setCell(sheet, 5, 6, companyInfo.getPhoneNumber());
                setCell(sheet, 7, 2, companyInfo.getShippingAddress());
            }

            setCell(sheet, 3, 2, formatKoreanDate(request.getRequestDate()));
            setCell(sheet, 6, 2, request.getSiteName());
            setCell(sheet, 6, 4, request.getMaintenanceType());
            setCell(sheet, 6, 6, request.getPaymentType());

            List<RepairProduct> products = request.getProducts() == null ? List.of() : request.getProducts();
            Row templateRow = sheet.getRow(TEMPLATE_PRODUCT_ROW_INDEX);
            if (templateRow == null) {
                templateRow = sheet.createRow(TEMPLATE_PRODUCT_ROW_INDEX);
            }

            int no = 1;

            for (int i = 0; i < products.size(); i++) {
                RepairProduct product = products.get(i);

                int pageIndex = i / MAX_PRODUCTS_PER_PAGE;
                int rowOffsetInPage = i % MAX_PRODUCTS_PER_PAGE;
                int targetRowIndex = TEMPLATE_PRODUCT_ROW_INDEX + (pageIndex * MAX_PRODUCTS_PER_PAGE) + rowOffsetInPage;

                if (rowOffsetInPage == 0 && pageIndex > 0) {
                    addPageBreak(sheet, targetRowIndex - 1);
                }

                Row row = getOrCreateRow(sheet, targetRowIndex);
                copyRowStyle(templateRow, row);

                setCell(row, 0, String.valueOf(no++));
                setCell(row, 1, valueOrEmpty(product.getBoardName()));
                setCell(row, 2, valueOrEmpty(product.getSerialNo()));
                setCell(row, 3, valueOrEmpty(product.getDefectContent()));
                setCell(row, 4, "");
            }

            if (products.isEmpty()) {
                Row row = getOrCreateRow(sheet, TEMPLATE_PRODUCT_ROW_INDEX);
                copyRowStyle(templateRow, row);
                setCell(row, 0, "");
                setCell(row, 1, "");
                setCell(row, 2, "");
                setCell(row, 3, "");
                setCell(row, 4, "");
            }

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            String fileName = URLEncoder.encode("repair-request-template.xlsx", StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

            workbook.write(response.getOutputStream());
            response.flushBuffer();
        }
    }

    private String formatKoreanDate(java.time.LocalDate date) {
        if (date == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", Locale.KOREAN);
        return date.format(formatter);
    }

    private Resource resolveTemplateResource() {
        Resource[] candidates = new Resource[] {
                new ClassPathResource("repair-request-template.xlsx"),
                new ClassPathResource("templates/repair-request-template.xlsx"),
                new ClassPathResource("excel/repair-request-template.xlsx"),
                new FileSystemResource("src/main/resources/repair-request-template.xlsx"),
                new FileSystemResource("src/main/resources/templates/repair-request-template.xlsx")
        };

        for (Resource resource : candidates) {
            if (resource.exists()) {
                return resource;
            }
        }

        throw new IllegalStateException("엑셀 템플릿 파일을 찾을 수 없습니다.");
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private void setCell(Sheet sheet, int rowIdx, int colIdx, String value) {
        Row row = getOrCreateRow(sheet, rowIdx);
        setCell(row, colIdx, value);
    }

    private void setCell(Row row, int colIdx, String value) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) {
            cell = row.createCell(colIdx);
        }
        cell.setCellValue(value == null ? "" : value);
    }

    private Row getOrCreateRow(Sheet sheet, int rowIdx) {
        Row row = sheet.getRow(rowIdx);
        if (row == null) {
            row = sheet.createRow(rowIdx);
        }
        return row;
    }

    private void copyRowStyle(Row sourceRow, Row targetRow) {
        targetRow.setHeight(sourceRow.getHeight());

        short lastCellNum = sourceRow.getLastCellNum();
        if (lastCellNum < 0) {
            return;
        }

        for (int i = 0; i < lastCellNum; i++) {
            Cell sourceCell = sourceRow.getCell(i);
            if (sourceCell == null) {
                continue;
            }

            Cell targetCell = targetRow.getCell(i);
            if (targetCell == null) {
                targetCell = targetRow.createCell(i);
            }

            targetCell.setCellStyle(sourceCell.getCellStyle());
        }
    }

    private void addPageBreak(Sheet sheet, int rowIndex) {
        if (rowIndex >= 0) {
            sheet.setRowBreak(rowIndex);
        }
    }
}