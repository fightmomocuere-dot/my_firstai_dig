package com.example.controller;

import com.example.entity.User;
import com.example.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/user")
// 删掉了 @CrossOrigin("*")，统一用WebConfig全局跨域
public class UserController {
    @Autowired
    private UserMapper userMapper;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        // 打印接收的数据，判断是否为null
        System.out.println("接收注册参数 username=" + user.getUsername() + " password=" + user.getPassword());
        User exist = userMapper.selectByUsername(user.getUsername());
        if (exist != null) {
            return "exist";
        }
        userMapper.insert(user);
        return "ok";
    }

    @PostMapping("/login")
    public String login(@RequestBody User user, HttpSession session) {
        System.out.println("登录接收参数 username=" + user.getUsername() + " password=" + user.getPassword());
        User loginUser = userMapper.selectByUsername(user.getUsername());
        if (loginUser != null && loginUser.getPassword().equals(user.getPassword())) {
            session.setAttribute("loginUser", loginUser);
            return "ok";
        }
        return "fail";
    }

    @PostMapping("/checkLogin")
    public String checkLogin(HttpSession session) {
        User loginUser = (User) session.getAttribute("loginUser");
        return loginUser == null ? "no" : "yes";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loginUser");
        return "ok";
    }
}