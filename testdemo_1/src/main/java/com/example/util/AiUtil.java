package com.example.util;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiUtil {

    private static final String API_KEY = "sk-ic-78822e3293e1781ade8614ccfa169f0c9a0636d9885d9ed1";
    private static final String API_URL = "https://image.qzcy3.top/api/v1/chat/completions";
    private static final RestTemplate restTemplate = new RestTemplate();

    /**
     * 调用 AI 接口，返回代码块内容（如果存在），否则返回原文本
     *
     * @param messageList 历史对话列表
     * @return 提取后的代码（或原内容）
     */
    public static String getAiAnswer(List<Map<String, String>> messageList) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-5.5");
        body.put("messages", messageList);
        body.put("temperature", 0.7);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", API_KEY);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(API_URL, request, Map.class);
            Map<String, Object> res = response.getBody();
            if (res == null || !res.containsKey("choices")) {
                return "AI 响应异常：缺少 choices 字段";
            }
            List<Map<String, Object>> choices = (List<Map<String, Object>>) res.get("choices");
            if (choices == null || choices.isEmpty()) {
                return "AI 响应异常：choices 为空";
            }
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            if (message == null || !message.containsKey("content")) {
                return "AI 响应异常：缺少 content";
            }
            String content = (String) message.get("content");
            // 提取代码块
            String extractedCode = extractCodeFromMarkdown(content);
            // 如果提取成功则返回代码，否则返回原内容
            return extractedCode != null ? extractedCode : content;
        } catch (Exception e) {
            e.printStackTrace();
            return "AI接口调用失败：" + e.getMessage();
        }
    }

    /**
     * 从 Markdown 文本中提取第一个代码块的内容
     *
     * @param markdown 包含代码块的 Markdown 文本
     * @return 代码块内容（去除 ``` 标记），若无代码块则返回 null
     */
    private static String extractCodeFromMarkdown(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return null;
        }
        // 匹配 ```语言? 代码内容 ```，支持或不支持语言标识
        // 模式：```(?:[a-zA-Z0-9]+)?\s*([\s\S]*?)```
        // 使用非贪婪匹配，并去除前后空白
        Pattern pattern = Pattern.compile("```(?:[a-zA-Z0-9]+)?\\s*([\\s\\S]*?)```");
        Matcher matcher = pattern.matcher(markdown);
        if (matcher.find()) {
            // 取第一个匹配的代码块内容，去除首尾空白
            String code = matcher.group(1).trim();
            return code.isEmpty() ? null : code;
        }
        return null;
    }
}