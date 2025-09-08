package com.company.notice.presentation.controller;

import com.company.notice.application.usecase.GetNoticeStatisticsUseCase;
import com.company.notice.application.dto.NoticeStatisticsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final GetNoticeStatisticsUseCase getNoticeStatisticsUseCase;

    @GetMapping("/notices/{noticeId}/read-stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('FRANCHISE_ADMIN')")
    public ResponseEntity<NoticeStatisticsDto> getNoticeReadStatistics(@PathVariable String noticeId) {
        NoticeStatisticsDto stats = getNoticeStatisticsUseCase.execute(noticeId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // TODO: 실제 데이터 조회 로직 구현
        stats.put("totalNotices", 25);
        stats.put("totalUsers", 150);
        stats.put("totalFranchises", 5);
        stats.put("todayNotices", 3);
        stats.put("averageReadRate", 85.5);

        return ResponseEntity.ok(stats);
    }
}
