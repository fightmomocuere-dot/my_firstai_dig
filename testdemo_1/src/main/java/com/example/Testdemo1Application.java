package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// 扫描所有Mapper接口，解决数据库mapper无法注入、实体识别异常问题
@MapperScan("com.example.mapper")
public class Testdemo1Application {
	public static void main(String[] args) {
		SpringApplication.run(Testdemo1Application.class, args);
	}
}