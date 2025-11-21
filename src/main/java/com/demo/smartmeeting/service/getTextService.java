package com.demo.smartmeeting.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class getTextService {

    private String extractedText;

    public String extractTextFromFile(MultipartFile file) throws IOException, TikaException {
        // 打印日志，查看文件大小
        System.out.println("文件大小为: " + file.getSize());

        // 使用 BufferedReader 手动读取文件内容，确认是否有内容
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            System.out.println("手动读取的内容为: " + content.toString());
            this.extractedText=content.toString();
        } catch (Exception e) {
            System.out.println("手动读取文件出错: " + e.getMessage());
        }

        // 使用 Tika 进行文本提取
        /*Tika tika = new Tika();
        String extractedText = tika.parseToString(file.getInputStream());
        System.out.println("Tika转换的内容为：" + extractedText);*/

        return extractedText;
    }
}
