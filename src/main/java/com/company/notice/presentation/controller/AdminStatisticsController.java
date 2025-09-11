package com.company.notice.presentation.controller;

import com.company.notice.application.usecase.GetNoticeStatisticsUseCase;
import com.company.notice.application.dto.NoticeStatisticsDto;
import com.company.notice.domain.notice.repository.NoticeRepository;
import com.company.notice.domain.notice.repository.NoticeReadStatusRepository;
import com.company.notice.domain.user.repository.UserRepository;
import com.company.notice.domain.franchise.repository.FranchiseRepository;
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
    private final NoticeRepository noticeRepository;
    private final UserRepository userRepository;
    private final FranchiseRepository franchiseRepository;
    private final NoticeReadStatusRepository noticeReadStatusRepository;

    @GetMapping("/notices/{noticeId}/read-stats")
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('FRANCHISE_ADMIN')")
    public ResponseEntity<NoticeStatisticsDto> getNoticeReadStatistics(@PathVariable String noticeId) {
        NoticeStatisticsDto stats = getNoticeStatisticsUseCase.execute(noticeId);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        long totalNotices = noticeRepository.count();
        long totalUsers = userRepository.count();
        long totalFranchises = franchiseRepository.count();
        long todayNotices = noticeRepository.countByCreatedAtAfter(java.time.LocalDate.now().atStartOfDay());
        double averageReadRate = noticeReadStatusRepository.calculateAverageReadRate();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalNotices", totalNotices);
        stats.put("totalUsers", totalUsers);
        stats.put("totalFranchises", totalFranchises);
        stats.put("todayNotices", todayNotices);
        stats.put("averageReadRate", averageReadRate);

        return ResponseEntity.ok(stats);
    }
}
