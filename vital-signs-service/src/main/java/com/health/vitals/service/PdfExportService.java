package com.health.vitals.service;

import com.health.common.entity.VitalSigns;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.property.HorizontalAlignment;
import com.itextpdf.layout.property.TextAlignment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DeviceRgb HEADER_COLOR = new DeviceRgb(64, 158, 255);
    private static final DeviceRgb ALTERNATE_COLOR = new DeviceRgb(240, 248, 255);

    public byte[] exportToPdf(Long userId, String userName, List<VitalSigns> vitalSignsList) {
        if (vitalSignsList == null || vitalSignsList.isEmpty()) {
            return new byte[0];
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            pdfDoc.setDefaultPageSize(PageSize.A4.rotate());

            try (Document document = new Document(pdfDoc)) {
                PdfFont font = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");

                addTitle(document, font);
                addHeaderInfo(document, font, userId, userName);
                addVitalsTable(document, font, vitalSignsList);
                addFooter(document, font);
            }

            log.info("导出PDF成功，记录数: {}", vitalSignsList.size());
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("导出PDF失败: {}", e.getMessage(), e);
            throw new RuntimeException("导出PDF失败", e);
        }
    }

    private void addTitle(Document document, PdfFont font) {
        Paragraph title = new Paragraph("个人健康体征数据报告")
                .setFont(font)
                .setFontSize(24)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20);
        document.add(title);
    }

    private void addHeaderInfo(Document document, PdfFont font, Long userId, String userName) {
        Table infoTable = new Table(4);
        infoTable.setWidth(100);
        infoTable.setHorizontalAlignment(HorizontalAlignment.CENTER);

        addInfoCell(infoTable, font, "用户ID:", String.valueOf(userId));
        addInfoCell(infoTable, font, "用户名称:", userName != null ? userName : "");
        addInfoCell(infoTable, font, "生成时间:", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        addInfoCell(infoTable, font, "数据条数:", String.valueOf(0));

        document.add(infoTable);
        document.add(new Paragraph("\n"));
    }

    private void addInfoCell(Table table, PdfFont font, String label, String value) {
        Cell labelCell = new Cell()
                .add(new Paragraph(label).setFont(font).setFontSize(10))
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT);
        table.addCell(labelCell);

        Cell valueCell = new Cell()
                .add(new Paragraph(value).setFont(font).setFontSize(10).setBold())
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.LEFT);
        table.addCell(valueCell);
    }

    private void addVitalsTable(Document document, PdfFont font, List<VitalSigns> vitalSignsList) {
        float[] columnWidths = {120, 80, 80, 70, 60, 70, 80, 70, 100};
        Table table = new Table(columnWidths);
        table.setWidth(100);

        String[] headers = {"记录时间", "收缩压", "舒张压", "心率", "体温", "血氧", "血糖", "体重", "备注"};
        for (String header : headers) {
            Cell cell = new Cell()
                    .add(new Paragraph(header).setFont(font).setFontSize(10).setBold())
                    .setBackgroundColor(HEADER_COLOR)
                    .setFontColor(ColorConstants.WHITE)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBorder(new SolidBorder(ColorConstants.BLACK, 0.5f));
            table.addCell(cell);
        }

        for (int i = 0; i < vitalSignsList.size(); i++) {
            VitalSigns vs = vitalSignsList.get(i);
            DeviceRgb bgColor = (i % 2 == 0) ? ColorConstants.WHITE : ALTERNATE_COLOR;

            addTableCell(table, font, vs.getRecordTime() != null ? vs.getRecordTime().format(DATE_FORMATTER) : "", bgColor);
            addTableCell(table, font, vs.getSystolicPressure() != null ? vs.getSystolicPressure() + " mmHg" : "", bgColor);
            addTableCell(table, font, vs.getDiastolicPressure() != null ? vs.getDiastolicPressure() + " mmHg" : "", bgColor);
            addTableCell(table, font, vs.getHeartRate() != null ? vs.getHeartRate() + " 次/分" : "", bgColor);
            addTableCell(table, font, vs.getTemperature() != null ? vs.getTemperature() + " °C" : "", bgColor);
            addTableCell(table, font, vs.getOxygenSaturation() != null ? vs.getOxygenSaturation() + " %" : "", bgColor);
            addTableCell(table, font, vs.getBloodGlucose() != null ? vs.getBloodGlucose() + " mmol/L" : "", bgColor);
            addTableCell(table, font, vs.getWeight() != null ? vs.getWeight() + " kg" : "", bgColor);
            addTableCell(table, font, vs.getRemarks() != null ? vs.getRemarks() : "", bgColor);
        }

        document.add(table);
    }

    private void addTableCell(Table table, PdfFont font, String content, DeviceRgb bgColor) {
        Cell cell = new Cell()
                .add(new Paragraph(content).setFont(font).setFontSize(9))
                .setBackgroundColor(bgColor)
                .setTextAlignment(TextAlignment.CENTER)
                .setBorder(new SolidBorder(ColorConstants.BLACK, 0.5f));
        table.addCell(cell);
    }

    private void addFooter(Document document, PdfFont font) {
        document.add(new Paragraph("\n"));
        Paragraph footer = new Paragraph("本报告由个人健康管理平台自动生成，仅供参考。")
                .setFont(font)
                .setFontSize(9)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY);
        document.add(footer);
    }
}
