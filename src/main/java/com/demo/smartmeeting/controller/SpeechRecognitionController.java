package com.demo.smartmeeting.controller;

import com.demo.smartmeeting.service.SpeechRecognitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PreDestroy;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/voice-to-text")
public class SpeechRecognitionController {

    private final SpeechRecognitionService speechRecognitionService;

    @Autowired
    public SpeechRecognitionController(SpeechRecognitionService speechRecognitionService) {
        this.speechRecognitionService = speechRecognitionService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> convertSpeechToText(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            String result = speechRecognitionService.recognizeSpeech(file);
            response.put("text", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Error recognizing speech: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PreDestroy
    public void onDestroy() {
        speechRecognitionService.shutdown();
    }
}

