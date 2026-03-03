package com.atechnics.taskcollectormtl.controller;

import com.atechnics.taskcollectormtl.service.ExcelProcessorService;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.nio.charset.StandardCharsets;


@Controller
public class FileUploadController {

    private final ExcelProcessorService excelProcessorService;

    @Autowired
    public FileUploadController(ExcelProcessorService excelProcessorService) {
        this.excelProcessorService = excelProcessorService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("message", "Загрузите файл Excel для обработки");
        return "upload";
    }

    @PostMapping("/upload")
    public ResponseEntity<byte[]> uploadFile(@RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            // Обрабатываем файл и получаем результат в виде байтового массива
            byte[] processedFile = excelProcessorService.processExcelFile(file);

            // Получаем оригинальное имя файла без расширения
            String originalFilename = file.getOriginalFilename();
            String baseName = originalFilename != null
                    ? FilenameUtils.removeExtension(originalFilename)
                    : "processed";

            // Формируем имя для нового файла
            String outputFilename = baseName + "_Panels.xlsx";

            // Создаем Content-Disposition с поддержкой Unicode
            ContentDisposition contentDisposition = ContentDisposition.builder("attachment")
                    .filename(outputFilename, StandardCharsets.UTF_8)
                    .build();

            // Возвращаем обработанный файл для скачивания
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(processedFile);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(("Ошибка при обработке файла: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }
}