package com.example.demo.shared.exception;

import org.springframework.http.HttpStatus;

/**
 * خطای قابل نمایش به کاربر. پیام این خطا عیناً به کلاینت برگردانده می‌شود.
 * هر خطای داخلی دیگر (مثل خطای دیتابیس) پیام خام ندارد.
 *
 * سازنده تک‌آرگومانی برای سازگاری با کدهای موجود (پیش‌فرض 400) نگه داشته شده است.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String messageFa) {
        this(HttpStatus.BAD_REQUEST, messageFa);
    }

    public BusinessException(HttpStatus status, String messageFa) {
        super(messageFa);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}