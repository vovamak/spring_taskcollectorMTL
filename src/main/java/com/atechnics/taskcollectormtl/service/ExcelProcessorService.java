package com.atechnics.taskcollectormtl.service;


import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExcelProcessorService {

    private Map<String, ArrayList<String>> panels = new HashMap<>();

    public byte[] processExcelFile(MultipartFile file) throws IOException {
        // Очищаем мапу перед обработкой нового файла
        panels.clear();

        // Читаем файл из MultipartFile
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheet("ACCESS");

            if (sheet == null) {
                throw new IllegalArgumentException("Лист 'ACCESS' не найден в файле");
            }

            // Собираем данные
            collectPanelData(sheet);

            // Записываем результаты
            return writeResults(workbook, sheet);
        }
    }

    private void collectPanelData(Sheet sheet) {
        Iterator<Row> rowIterator = sheet.rowIterator();
        rowIterator.next();// IF заголовки
        while (rowIterator.hasNext()) {

            Row row = rowIterator.next();
            if(isRowIntoWP(row)){addPanel(getString(row.getCell(2)),getString(row.getCell(1)));}

        }
    }

    private boolean isRowIntoWP(Row row) {
        if (row.getCell(0).getNumericCellValue() > 0) return true;
        return false;
    }

    public void addPanel(String panel,String Task){
        if(panels.containsKey(panel)){panels.get(panel).add(Task);
        }else {
            panels.put(panel,new ArrayList<>());
            panels.get(panel).add(Task);
        }
    }

    private String tasksToString(ArrayList<String> tasks) {
        return tasks.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", "));
    }

    private byte[] writeResults(Workbook workbook, Sheet sheet) throws IOException {
        // Создаем стиль для ячеек
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);

        Iterator<Row> rowIterator = sheet.rowIterator();

        // Пропускаем заголовки
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (isRowIntoWP(row)) {
                String panel = getString(row.getCell(2));
                if (panels.containsKey(panel)) {
                    // Создаем новую ячейку в конце строки
                    int lastCellNum = row.getLastCellNum();
                    Cell cell = row.createCell(lastCellNum != -1 ? lastCellNum : 0);
                    cell.setCellStyle(style);
                    cell.setCellValue(tasksToString(panels.get(panel)));
                }
            }
        }

        // Записываем в байтовый массив вместо файла
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            workbook.write(baos);
            return baos.toByteArray();
        }
    }

    public String getString(Cell cell) {
        String s=null;
        switch (cell.getCellType()) {
            case STRING :
                return (cell.getStringCellValue());



            case NUMERIC :
                return String.format("%.0f", cell.getNumericCellValue());

        }
        return s;




    }
}