package com.acn.teamsalert.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final RestTemplate restTemplate;

    @Value("${webhook.url}")
    private String webhookUrl;

    public void sendAlert() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String formattedNow = now.format(formatter);

        Map<String, Object> textBlock = new HashMap<>();
        textBlock.put("type", "TextBlock");
        textBlock.put("text", "Error detected at " + formattedNow + "! Please check immediately.");

        List<Map<String, Object>> bodyList = new ArrayList<>();
        bodyList.add(textBlock);

        Map<String, Object> content = new HashMap<>();
        content.put("type", "AdaptiveCard");
        content.put("body", bodyList);
        content.put("version", "1.2");

        Map<String, Object> attachment = new HashMap<>();
        attachment.put("contentType", "application/vnd.microsoft.card.adaptive");
        attachment.put("content", content);

        List<Map<String, Object>> attachments = new ArrayList<>();
        attachments.add(attachment);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("attachments", attachments);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        restTemplate.postForEntity(webhookUrl, request, String.class);
    }
}
