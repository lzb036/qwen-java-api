package com.demo.smartmeeting.controller;

import com.demo.smartmeeting.service.getTextService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class getTextController {

    @Autowired
    private getTextService textService;

    // 文件上传接口
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件不能为空");
        }

        try {
            // 打印文件信息
            System.out.println("文件名称: " + file.getOriginalFilename());
            System.out.println("文件类型: " + file.getContentType());
            // 调用服务层方法获取文本
            String extractedText = textService.extractTextFromFile(file);
            return ResponseEntity.ok(extractedText);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("无法处理文件: " + e.getMessage());
        }
    }
}
