package com.example.controller;

import com.example.entity.ChatRecord;
import com.example.entity.Dig;
import com.example.entity.User;
import com.example.mapper.ChatRecordMapper;
import com.example.util.AiUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dialog")

public class ChatController {
    @Autowired
    private ChatRecordMapper chatRecordMapper;

    @PostMapping("/send")
    public String sendMessage(@RequestBody Dig dig, HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        Integer userId = loginUser.getId();
        String question = dig.getQuestion();

        ChatRecord userMsg = new ChatRecord();
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setContent(question);
        chatRecordMapper.insert(userMsg);

        List<ChatRecord> recordList = chatRecordMapper.selectByUserId(userId);
        List<Map<String, String>> messageContext = new ArrayList<>();
        for (ChatRecord record : recordList) {
            Map<String, String> map = new HashMap<>();
            map.put("role", record.getRole());
            map.put("content", record.getContent());
            messageContext.add(map);
        }

        String aiAnswer = AiUtil.getAiAnswer(messageContext);

        ChatRecord aiMsg = new ChatRecord();
        aiMsg.setUserId(userId);
        aiMsg.setRole("assistant");
        aiMsg.setContent(aiAnswer);
        chatRecordMapper.insert(aiMsg);

        return aiAnswer;
    }

    @GetMapping("/getHistory")
    public List<ChatRecord> getUserChatHistory(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        return chatRecordMapper.selectByUserId(loginUser.getId());
    }

    @GetMapping("/clearHistory")
    public String clearUserHistory(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        chatRecordMapper.deleteByUserId(loginUser.getId());
        return "success";
    }
}