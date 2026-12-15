
package com.example.demo.schedule.dto;


import com.example.demo.schedule.domain.TimeSlot;
import java.time.LocalDateTime;

public record SlotResponse(Long id, LocalDateTime startAt, LocalDateTime endAt) {
    public static SlotResponse from(TimeSlot s) {
        return new SlotResponse(s.getId(), s.getStartAt(), s.getEndAt());
    }
}