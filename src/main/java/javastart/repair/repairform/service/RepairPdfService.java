package javastart.repair.repairform.service;

import jakarta.servlet.http.HttpServletResponse;
import javastart.repair.repairform.entity.RepairCompanyInfo;
import javastart.repair.repairform.entity.RepairProduct;
import javastart.repair.repairform.entity.RepairRequest;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class RepairPdfService {

    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float MARGIN = 40f;

    private static final float TITLE_Y = PAGE_HEIGHT - 50f;
    private static final float HEADER_TOP_Y = PAGE_HEIGHT - 85f;
    private static final float INFO_BOX_HEIGHT = 92f;
    private static final float TABLE_TOP_Y = 540f;
    private static final float ROW_HEIGHT = 28f;
    private static final int MAX_PRODUCTS_PER_PAGE = 10;

    public void writePdf(RepairRequest request, RepairCompanyInfo companyInfo, HttpServletResponse response) throws Exception {
        response.setContentType("application/pdf");
        String fileName = URLEncoder.encode("repair-request-template.pdf", StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        try (PDDocument document = new PDDocument()) {
            PDFont font = loadKoreanFontOrFallback(document);

            List<RepairProduct> products = request.getProducts() == null ? List.of() : request.getProducts();
            int pageCount = Math.max(1, (products.size() + MAX_PRODUCTS_PER_PAGE - 1) / MAX_PRODUCTS_PER_PAGE);

            for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);

                try (PDPageContentStream cs = new PDPageContentStream(document, page)) {
                    drawTitle(cs, font, "수리의뢰서");
                    drawBasicInfo(cs, font, request, companyInfo);
                    drawTableHeader(cs, font);

                    int start = pageIndex * MAX_PRODUCTS_PER_PAGE;
                    int end = Math.min(start + MAX_PRODUCTS_PER_PAGE, products.size());

                    float y = TABLE_TOP_Y - ROW_HEIGHT;
                    int no = start + 1;

                    for (int i = start; i < end; i++) {
                        RepairProduct product = products.get(i);
                        drawProductRow(cs, font, y, no++, product);
                        y -= ROW_HEIGHT;
                    }

                    if (products.isEmpty() && pageIndex == 0) {
                        drawProductRow(cs, font, TABLE_TOP_Y - ROW_HEIGHT, 1, null);
                    }

                    drawFooter(cs, font, pageIndex + 1, pageCount);
                }
            }

            document.save(response.getOutputStream());
            response.flushBuffer();
        }
    }

    private void drawBasicInfo(PDPageContentStream cs, PDFont font, RepairRequest request, RepairCompanyInfo companyInfo) throws Exception {
        float leftX = MARGIN;
        float rightX = PAGE_WIDTH / 2f + 10f;
        float boxWidth = (PAGE_WIDTH - (MARGIN * 2f) - 10f) / 2f;
        float boxTopY = HEADER_TOP_Y;

        drawSectionBox(cs, leftX, boxTopY, boxWidth, INFO_BOX_HEIGHT);
        drawSectionBox(cs, rightX, boxTopY, boxWidth, INFO_BOX_HEIGHT);

        drawText(cs, font, 11, "의뢰 정보", leftX + 8f, boxTopY + INFO_BOX_HEIGHT - 16f);
        drawText(cs, font, 11, "회사 정보", rightX + 8f, boxTopY + INFO_BOX_HEIGHT - 16f);

        float lineY1 = boxTopY + INFO_BOX_HEIGHT - 35f;
        float lineY2 = lineY1 - 18f;
        float lineY3 = lineY2 - 18f;
        float lineY4 = lineY3 - 18f;

        drawLabelValue(cs, font, "의뢰일", formatKoreanDate(request.getRequestDate()), leftX + 8f, lineY1);
        drawLabelValue(cs, font, "사이트명", valueOrEmpty(request.getSiteName()), leftX + 8f, lineY2);
        drawLabelValue(cs, font, "유지보수", valueOrEmpty(request.getMaintenanceType()), leftX + 8f, lineY3);
        drawLabelValue(cs, font, "결제유형", valueOrEmpty(request.getPaymentType()), leftX + 8f, lineY4);

        if (companyInfo != null) {
            drawLabelValue(cs, font, "회사명", valueOrEmpty(companyInfo.getCompanyName()), rightX + 8f, lineY1);
            drawLabelValue(cs, font, "담당자", valueOrEmpty(companyInfo.getRequesterName()), rightX + 8f, lineY2);
            drawLabelValue(cs, font, "연락처", valueOrEmpty(companyInfo.getPhoneNumber()), rightX + 8f, lineY3);
            drawMultilineLabelValue(cs, font, "주소", valueOrEmpty(companyInfo.getShippingAddress()), rightX + 8f, lineY4, boxWidth - 16f);
        } else {
            drawText(cs, font, 10, "회사 정보 없음", rightX + 8f, lineY1);
        }
    }

    private void drawLabelValue(PDPageContentStream cs, PDFont font, String label, String value, float x, float y) throws Exception {
        drawText(cs, font, 10, label + " : " + value, x, y);
    }

    private void drawMultilineLabelValue(PDPageContentStream cs, PDFont font, String label, String value, float x, float y, float maxWidth) throws Exception {
        String prefix = label + " : ";
        List<String> lines = wrapText(font, 10f, prefix + value, maxWidth);

        for (int i = 0; i < lines.size(); i++) {
            float offsetY = y - (i * 12f);
            drawText(cs, font, 10, lines.get(i), x, offsetY);
        }
    }

    private List<String> wrapText(PDFont font, float fontSize, String text, float maxWidth) throws Exception {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isBlank()) {
            lines.add("");
            return lines;
        }

        StringBuilder currentLine = new StringBuilder();
        String[] words = text.split(" ");

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }

            String candidate = currentLine.isEmpty() ? word : currentLine + " " + word;
            if (textWidth(font, fontSize, candidate) <= maxWidth) {
                currentLine.setLength(0);
                currentLine.append(candidate);
                continue;
            }

            if (!currentLine.isEmpty()) {
                lines.add(currentLine.toString());
                currentLine.setLength(0);
            }

            if (textWidth(font, fontSize, word) <= maxWidth) {
                currentLine.append(word);
            } else {
                lines.addAll(splitLongWord(font, fontSize, word, maxWidth));
            }
        }

        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

    private List<String> splitLongWord(PDFont font, float fontSize, String word, float maxWidth) throws Exception {
        List<String> parts = new ArrayList<>();
        StringBuilder part = new StringBuilder();

        for (char ch : word.toCharArray()) {
            String candidate = part + String.valueOf(ch);
            if (textWidth(font, fontSize, candidate) <= maxWidth) {
                part.append(ch);
                continue;
            }

            if (!part.isEmpty()) {
                parts.add(part.toString());
                part.setLength(0);
            }

            part.append(ch);
        }

        if (!part.isEmpty()) {
            parts.add(part.toString());
        }

        return parts;
    }

    private float textWidth(PDFont font, float fontSize, String text) throws Exception {
        return font.getStringWidth(text) / 1000f * fontSize;
    }

    private void drawText(PDPageContentStream cs, PDFont font, float size, String text, float x, float y) throws Exception {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(safeText(text));
        cs.endText();
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String formatKoreanDate(java.time.LocalDate date) {
        if (date == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy년 M월 d일 EEEE", Locale.KOREAN);
        return date.format(formatter);
    }

    private PDFont loadKoreanFontOrFallback(PDDocument document) {
        String[] candidatePaths = {
                "fonts/NanumGothic.ttf",
                "fonts/NotoSansKR-Regular.ttf"
        };

        for (String path : candidatePaths) {
            Resource fontResource = new ClassPathResource(path);
            if (!fontResource.exists()) {
                continue;
            }

            try (InputStream is = fontResource.getInputStream()) {
                return PDType0Font.load(document, is);
            } catch (Exception e) {
                throw new IllegalStateException("한글 PDF 생성용 폰트 로딩에 실패했습니다: " + path + ", 원인: " + e.getMessage(), e);
            }
        }

        throw new IllegalStateException("한글 PDF 생성용 폰트를 찾을 수 없습니다. 후보 경로: fonts/NanumGothic.ttf, fonts/NotoSansKR-Regular.ttf");
    }

    private void drawTitle(PDPageContentStream cs, PDFont font, String title) throws Exception {
        float titleWidth = textWidth(font, 18f, title);
        float x = (PAGE_WIDTH - titleWidth) / 2f;

        cs.beginText();
        cs.setFont(font, 18);
        cs.newLineAtOffset(x, TITLE_Y);
        cs.showText(title);
        cs.endText();

        drawLine(cs, MARGIN, TITLE_Y - 10f, PAGE_WIDTH - MARGIN, TITLE_Y - 10f);
    }

    private void drawTableHeader(PDPageContentStream cs, PDFont font) throws Exception {
        float x1 = MARGIN;
        float x2 = MARGIN + 40f;
        float x3 = MARGIN + 160f;
        float x4 = MARGIN + 285f;
        float x5 = PAGE_WIDTH - MARGIN;

        drawSectionBox(cs, x1, TABLE_TOP_Y, x5 - x1, ROW_HEIGHT);
        drawLine(cs, x2, TABLE_TOP_Y, x2, TABLE_TOP_Y + ROW_HEIGHT);
        drawLine(cs, x3, TABLE_TOP_Y, x3, TABLE_TOP_Y + ROW_HEIGHT);
        drawLine(cs, x4, TABLE_TOP_Y, x4, TABLE_TOP_Y + ROW_HEIGHT);

        drawText(cs, font, 10, "No", x1 + 10f, TABLE_TOP_Y + 9f);
        drawText(cs, font, 10, "보드명", x2 + 10f, TABLE_TOP_Y + 9f);
        drawText(cs, font, 10, "시리얼번호", x3 + 10f, TABLE_TOP_Y + 9f);
        drawText(cs, font, 10, "고장내용", x4 + 10f, TABLE_TOP_Y + 9f);
    }

    private void drawProductRow(PDPageContentStream cs, PDFont font, float y, int no, RepairProduct product) throws Exception {
        float x1 = MARGIN;
        float x2 = MARGIN + 40f;
        float x3 = MARGIN + 160f;
        float x4 = MARGIN + 285f;
        float x5 = PAGE_WIDTH - MARGIN;

        drawSectionBox(cs, x1, y, x5 - x1, ROW_HEIGHT);
        drawLine(cs, x2, y, x2, y + ROW_HEIGHT);
        drawLine(cs, x3, y, x3, y + ROW_HEIGHT);
        drawLine(cs, x4, y, x4, y + ROW_HEIGHT);

        drawText(cs, font, 10, String.valueOf(no), x1 + 10f, y + 9f);

        if (product != null) {
            drawClippedText(cs, font, 10, valueOrEmpty(product.getBoardName()), x2 + 8f, y + 9f, x3 - x2 - 12f);
            drawClippedText(cs, font, 10, valueOrEmpty(product.getSerialNo()), x3 + 8f, y + 9f, x4 - x3 - 12f);
            drawClippedText(cs, font, 10, valueOrEmpty(product.getDefectContent()), x4 + 8f, y + 9f, x5 - x4 - 12f);
        }
    }

    private void drawFooter(PDPageContentStream cs, PDFont font, int currentPage, int totalPage) throws Exception {
        String footer = currentPage + " / " + totalPage;
        float footerWidth = textWidth(font, 9f, footer);
        drawText(cs, font, 9, footer, PAGE_WIDTH - MARGIN - footerWidth, 25f);
    }

    private void drawSectionBox(PDPageContentStream cs, float x, float y, float width, float height) throws Exception {
        cs.addRect(x, y, width, height);
        cs.stroke();
    }

    private void drawLine(PDPageContentStream cs, float x1, float y1, float x2, float y2) throws Exception {
        cs.moveTo(x1, y1);
        cs.lineTo(x2, y2);
        cs.stroke();
    }

    private void drawClippedText(PDPageContentStream cs, PDFont font, float fontSize, String text, float x, float y, float maxWidth) throws Exception {
        String clipped = clipText(font, fontSize, text, maxWidth);
        drawText(cs, font, fontSize, clipped, x, y);
    }

    private String clipText(PDFont font, float fontSize, String text, float maxWidth) throws Exception {
        String safe = valueOrEmpty(text);
        if (safe.isEmpty()) {
            return "";
        }

        if (textWidth(font, fontSize, safe) <= maxWidth) {
            return safe;
        }

        String ellipsis = "...";
        float ellipsisWidth = textWidth(font, fontSize, ellipsis);
        StringBuilder builder = new StringBuilder();

        for (char ch : safe.toCharArray()) {
            String next = builder + String.valueOf(ch);
            if (textWidth(font, fontSize, next) + ellipsisWidth > maxWidth) {
                break;
            }
            builder.append(ch);
        }

        return builder + ellipsis;
    }
}
