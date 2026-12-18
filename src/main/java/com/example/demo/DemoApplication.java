package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// DemoApplication: مسئولیت و نقش این جزء را در ساختار سامانه مشخص می‌کند.
public class DemoApplication {

	// وابستگی‌ها و داده‌های این جزء باید با قرارداد لایه‌های مرتبط سازگار بمانند.
// تغییر این بخش را با توجه به اثر آن بر سایر قابلیت‌ها انجام دهید.
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
