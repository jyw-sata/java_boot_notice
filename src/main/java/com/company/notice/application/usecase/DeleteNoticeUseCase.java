package com.company.notice.application.usecase;

import com.company.notice.domain.notice.entity.Notice;
import com.company.notice.domain.notice.repository.NoticeRepository;
import com.company.notice.domain.notice.valueobject.NoticeId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class DeleteNoticeUseCase {
    private final NoticeRepository noticeRepository;

    public void execute(String noticeId) {
        Notice notice = noticeRepository.findById(NoticeId.of(noticeId))
            .orElseThrow(() -> new IllegalArgumentException("공지사항을 찾을 수 없습니다."));

        noticeRepository.delete(notice);
    }
}
