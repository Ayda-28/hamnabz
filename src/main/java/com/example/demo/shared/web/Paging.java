package com.example.demo.shared.web;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * NFR-14: قاعدهٔ مشترک صفحه‌بندی فهرست‌ها.
 * صفحه از ۰ شروع می‌شود؛ اندازه‌ی پیش‌فرض ۲۰ و حداکثر ۱۰۰ است و مقدار نامعتبر اصلاح می‌شود (خطا نمی‌دهد).
 * تعداد کل نتایج در هدر X-Total-Count برگردانده می‌شود و بدنه همان فهرست ساده می‌ماند.
 */
public final class Paging {

    public static final String TOTAL_COUNT_HEADER = "X-Total-Count";
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private Paging() {
    }

    public static Pageable of(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }
}
