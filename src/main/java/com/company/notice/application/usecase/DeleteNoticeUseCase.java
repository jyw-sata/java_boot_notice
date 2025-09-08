package com.company.notice.application.usecase;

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
        NoticeId id = NoticeId.of(noticeId);

        if (!noticeRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException("공지사항을 찾을 수 없습니다.");
        }
        noticeRepository.deleteById(id);
    }
}
