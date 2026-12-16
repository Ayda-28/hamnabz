package com.example.demo.shared.web;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** NFR-14: قاعدهٔ صفحه‌بندی (اندازهٔ پیش‌فرض، حداکثر و اصلاح مقدارهای نامعتبر). */
class PagingTest {

    private static final Sort SORT = Sort.by(Sort.Direction.DESC, "slot.startAt");

    @Test
    void normalValuesAreKept() {
        Pageable p = Paging.of(2, 50, SORT);
        assertEquals(2, p.getPageNumber());
        assertEquals(50, p.getPageSize());
        assertEquals(SORT, p.getSort());
    }

    @Test
    void sizeIsCappedAtMax() {
        assertEquals(Paging.MAX_SIZE, Paging.of(0, 100000, SORT).getPageSize());
    }

    @Test
    void zeroOrNegativeSizeBecomesOne() {
        assertEquals(1, Paging.of(0, 0, SORT).getPageSize());
        assertEquals(1, Paging.of(0, -5, SORT).getPageSize());
    }

    @Test
    void negativePageBecomesFirstPage() {
        assertEquals(0, Paging.of(-3, 20, SORT).getPageNumber());
    }

    @Test
    void defaultSizeIsTwenty() {
        assertEquals(20, Paging.DEFAULT_SIZE);
    }
}
