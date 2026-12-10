package com.example.demo.common;

/**
 * خطای قابل نمایش به کاربر. پیام این خطا عیناً به کلاینت برگردانده می‌شود.
 * هر خطای داخلی دیگر (مثل خطای دیتابیس) پیام خام ندارد.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String messageFa) {
        super(messageFa);
    }
}