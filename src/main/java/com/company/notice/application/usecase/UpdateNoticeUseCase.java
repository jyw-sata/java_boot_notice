package com.company.notice.application.usecase;

import com.company.notice.domain.notice.entity.Notice;
import com.company.notice.domain.notice.repository.NoticeRepository;
import com.company.notice.domain.notice.valueobject.NoticeId;
import com.company.notice.application.dto.UpdateNoticeRequest;
import com.company.notice.application.dto.NoticeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class UpdateNoticeUseCase {
    private final NoticeRepository noticeRepository;

    public NoticeDto execute(String noticeId, UpdateNoticeRequest request) {
        Notice notice = noticeRepository.findById(NoticeId.of(noticeId))
            .orElseThrow(() -> new IllegalArgumentException("공지사항을 찾을 수 없습니다."));

        notice.updateContent(request.getTitle(), request.getContent());
        Notice updatedNotice = noticeRepository.save(notice);

        return NoticeDto.builder()
            .id(updatedNotice.getId().getValue())
            .title(updatedNotice.getTitle())
            .content(updatedNotice.getContent().getValue())
            .important(updatedNotice.isImportant())
            .targetType(updatedNotice.getTargetType())
            .targetValues(updatedNotice.getTargetValues())
            .createdAt(updatedNotice.getCreatedAt())
            .updatedAt(updatedNotice.getUpdatedAt())
            .createdBy(updatedNotice.getCreatedBy().getValue())
            .status(updatedNotice.getStatus())
            .build();
    }
}
