package com.demo.smartmeeting.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import com.alibaba.nls.client.AccessToken;
import com.alibaba.nls.client.protocol.InputFormatEnum;
import com.alibaba.nls.client.protocol.NlsClient;
import com.alibaba.nls.client.protocol.SampleRateEnum;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriber;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriberListener;
import com.alibaba.nls.client.protocol.asr.SpeechTranscriberResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SpeechTranscriberDemoTest {

    private static final Logger logger = LoggerFactory.getLogger(SpeechTranscriberDemoTest.class);

    // 阿里云的配置信息
    private String appKey = ""; // 替换为你的appKey
    private String accessKeyId = ""; // 替换为你的accessKeyId
    private String accessKeySecret = ""; // 替换为你的accessKeySecret
    private String gatewayUrl = ""; // 替换为你的gatewayUrl

    private NlsClient client;
    private StringBuilder finalResult = new StringBuilder(); // 用于存储最终识别结果

    public void init() {
        AccessToken accessToken = new AccessToken(accessKeyId, accessKeySecret);
        try {
            logger.info("Initializing with AccessKeyId: " + accessKeyId);
            accessToken.apply();
            logger.info("get token: " + accessToken.getToken() + ", expire time: " + accessToken.getExpireTime());

            if (gatewayUrl == null || gatewayUrl.isEmpty()) {
                throw new IllegalArgumentException("Invalid Gateway URL");
            }

            client = new NlsClient(gatewayUrl, accessToken.getToken());
        } catch (IOException e) {
            logger.error("Failed to create AccessToken or NlsClient", e);
        }
    }

    private SpeechTranscriberListener getTranscriberListener() {
        return new SpeechTranscriberListener() {
            @Override
            public void onTranscriptionResultChange(SpeechTranscriberResponse response) {
                String result = response.getTransSentenceText();
                logger.info("Intermediate result: " + result);
                finalResult.append(result).append(" ");
            }

            @Override
            public void onTranscriberStart(SpeechTranscriberResponse response) {
                logger.info("task_id: " + response.getTaskId() + ", name: " + response.getName() + ", status: " + response.getStatus());
            }

            @Override
            public void onSentenceBegin(SpeechTranscriberResponse response) {
                logger.info("Sentence started with task_id: " + response.getTaskId());
            }

            @Override
            public void onSentenceEnd(SpeechTranscriberResponse response) {
                String result = response.getTransSentenceText();
                logger.info("Sentence finished: " + result);
                finalResult.append(result).append(" ");
            }

            @Override
            public void onTranscriptionComplete(SpeechTranscriberResponse response) {
                logger.info("Transcription complete with task_id: " + response.getTaskId());
            }

            @Override
            public void onFail(SpeechTranscriberResponse response) {
                logger.error("Transcription failed with task_id: " + response.getTaskId() + ", status: " + response.getStatus() + ", status_text: " + response.getStatusText());
            }
        };
    }

    public static int getSleepDelta(int dataSize, int sampleRate) {
        int sampleBytes = 16;
        int soundChannel = 1;
        return (dataSize * 10 * 8000) / (160 * sampleRate);
    }

    public void process(String filepath) {
        SpeechTranscriber transcriber = null;
        try {
            transcriber = new SpeechTranscriber(client, getTranscriberListener());
            transcriber.setAppKey(appKey);
            transcriber.setFormat(InputFormatEnum.PCM);
            transcriber.setSampleRate(SampleRateEnum.SAMPLE_RATE_16K);
            transcriber.setEnableIntermediateResult(true);
            transcriber.setEnablePunctuation(true);
            transcriber.setEnableITN(false);

            transcriber.start();

            File file = new File(filepath);
            FileInputStream fis = new FileInputStream(file);
            byte[] b = new byte[3200];
            int len;
            while ((len = fis.read(b)) > 0) {
                logger.info("send data pack length: " + len);
                transcriber.send(b, len);
                int deltaSleep = getSleepDelta(len, 16000);
                Thread.sleep(deltaSleep);
            }

            long now = System.currentTimeMillis();
            logger.info("ASR wait for complete");
            transcriber.stop();
            logger.info("ASR latency : " + (System.currentTimeMillis() - now) + " ms");
        } catch (Exception e) {
            logger.error("Error during transcription process", e);
        } finally {
            if (transcriber != null) {
                transcriber.close();
            }
        }
        // 打印最终识别结果
        logger.info("Final Recognized Text: " + finalResult.toString().trim());
    }

    public void shutdown() {
        client.shutdown();
    }

    public static void main(String[] args) {
        SpeechTranscriberDemoTest demo = new SpeechTranscriberDemoTest();
        demo.init();
        String filepath = "received_audio.wav";  // 这里放置你的音频文件路径
        demo.process(filepath);
        demo.shutdown();
    }
}
