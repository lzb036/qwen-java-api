package com.demo.smartmeeting.service;

import com.alibaba.nls.client.AccessToken;
import com.alibaba.nls.client.protocol.InputFormatEnum;
import com.alibaba.nls.client.protocol.NlsClient;
import com.alibaba.nls.client.protocol.SampleRateEnum;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriber;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriberListener;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriberResponse;
import com.demo.smartmeeting.utils.AliyunConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class SpeechRecognitionService {

    private static final Logger logger = LoggerFactory.getLogger(SpeechRecognitionService.class);

    private final AliyunConfig aliyunConfig;
    private NlsClient client;
    private StringBuilder recognizedText;

    @Autowired
    public SpeechRecognitionService(AliyunConfig aliyunConfig) {
        this.aliyunConfig = aliyunConfig;
        try {
            client = new NlsClient(aliyunConfig.getGatewayUrl(), getAccessToken());
        } catch (IOException e) {
            logger.error("Failed to create NlsClient", e);
        }
    }

    private String getAccessToken() throws IOException {
        // 使用AccessToken对象获取token
        AccessToken accessToken = new AccessToken(aliyunConfig.getAccessKeyId(), aliyunConfig.getAccessKeySecret());
        accessToken.apply();
        return accessToken.getToken();
    }

    private SpeechTranscriberListener getTranscriberListener() {
        return new SpeechTranscriberListener() {
            @Override
            public void onTranscriberStart(SpeechTranscriberResponse response) {
                logger.info("Transcriber start: Task ID: " + response.getTaskId());
            }

            @Override
            public void onSentenceBegin(SpeechTranscriberResponse response) {
                logger.info("Sentence begin: Task ID: " + response.getTaskId());
            }

            @Override
            public void onTranscriptionResultChange(SpeechTranscriberResponse response) {
                // 在此处直接替换 recognizedText 的内容，而不是拼接
                recognizedText.setLength(0);  // 清空之前的内容
                recognizedText.append(response.getTransSentenceText());  // 将新的结果存入
                logger.info("Transcription result change: Task ID: " + response.getTaskId() + " - Text: " + response.getTransSentenceText());
            }

            @Override
            public void onSentenceEnd(SpeechTranscriberResponse response) {
                logger.info("Sentence end: Task ID: " + response.getTaskId() + " - Text: " + response.getTransSentenceText());
            }

            @Override
            public void onTranscriptionComplete(SpeechTranscriberResponse response) {
                logger.info("Transcription complete: Task ID: " + response.getTaskId());
                logger.info("Final recognized text: " + recognizedText.toString().trim());
            }

            @Override
            public void onFail(SpeechTranscriberResponse response) {
                logger.error("Transcription failed: Task ID: " + response.getTaskId() + " - Error: " + response.getStatusText());
            }
        };
    }

    public String recognizeSpeech(MultipartFile file) {
        SpeechTranscriber transcriber = null;
        recognizedText = new StringBuilder(); // 初始化识别文本的存储
        String localFilePath = "received_audio.wav"; // 保存的本地文件路径
        try {
            // 保存文件到本地
            Files.copy(file.getInputStream(), Paths.get(localFilePath), StandardCopyOption.REPLACE_EXISTING);

            transcriber = new SpeechTranscriber(client, getTranscriberListener());
            transcriber.setAppKey(aliyunConfig.getAppKey());
            transcriber.setFormat(InputFormatEnum.PCM); // 确认音频格式为PCM
            transcriber.setSampleRate(SampleRateEnum.SAMPLE_RATE_16K);
            transcriber.setEnableIntermediateResult(true); // 启用中间结果
            transcriber.setEnablePunctuation(true);
            transcriber.setEnableITN(false);

            transcriber.start();

            // 使用保存到本地的音频文件进行识别
            try (FileInputStream fis = new FileInputStream(new File(localFilePath))) {
                byte[] buffer = new byte[3200];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    transcriber.send(buffer, bytesRead);
                    logger.info("Sent " + bytesRead + " bytes to Alibaba Cloud.");
                    Thread.sleep(getSleepDelta(bytesRead, 16000));
                }
            }

            transcriber.stop();
            logger.info("Finished sending audio data. Waiting for recognition result...");
            return recognizedText.toString().trim(); // 返回识别到的文本

        } catch (Exception e) {
            logger.error("Speech recognition failed", e);
            return "Recognition failed.";
        } finally {
            if (transcriber != null) {
                transcriber.close();
            }
        }
    }

    private int getSleepDelta(int dataSize, int sampleRate) {
        int sampleBytes = 16;
        int soundChannel = 1;
        return (dataSize * 10 * 8000) / (160 * sampleRate);
    }

    public void shutdown() {
        if (client != null) {
            client.shutdown();
        }
    }
}
