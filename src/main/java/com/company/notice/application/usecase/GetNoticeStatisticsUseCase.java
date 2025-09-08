package com.company.notice.application.usecase;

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

        // TODO: 실제 통계 로직 구현
        // 현재는 더미 데이터 반환
        return NoticeStatisticsDto.builder()
            .noticeId(noticeId)
            .totalUsers(50)
            .readUsers(35)
            .unreadUsers(15)
            .readRate(70.0)
            .build();
    }
}
