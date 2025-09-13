package com.company.notice.application.usecase;

import com.company.notice.domain.notice.entity.Notice;
import com.company.notice.domain.notice.repository.NoticeRepository;
import com.company.notice.domain.notice.repository.NoticeReadStatusRepository;
import com.company.notice.domain.notice.valueobject.NoticeId;
import com.company.notice.application.dto.NoticeStatisticsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetNoticeStatisticsUseCase {
    private final NoticeRepository noticeRepository;
    private final NoticeReadStatusRepository noticeReadStatusRepository;

    public NoticeStatisticsDto execute(String noticeId) {
        NoticeId id = NoticeId.of(noticeId);

        Notice notice = noticeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("공지사항을 찾을 수 없습니다."));

        long totalUsers = noticeReadStatusRepository.countByNoticeId(id);
        long readUsers = noticeReadStatusRepository.countByNoticeIdAndReadIsTrue(id);
        long unreadUsers = totalUsers - readUsers;
        double readRate = totalUsers == 0 ? 0.0 : (readUsers * 100.0) / totalUsers;

        return NoticeStatisticsDto.builder()
            .noticeId(notice.getId().getValue())
            .totalUsers(totalUsers)
            .readUsers(readUsers)
            .unreadUsers(unreadUsers)
            .readRate(readRate)
            .build();
    }
}
