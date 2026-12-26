package com.lifeos.inbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InboxServiceTest {

    @Mock
    private InboxItemRepository inboxItemRepository;

    @InjectMocks
    private InboxService inboxService;

    @Test
    void captureTrimsTextAndDefaultsStatusToCaptured() {
        CreateInboxItemRequest request = new CreateInboxItemRequest(
                "  Semester Exam Notice  ",
                InboxSpace.EDUCATION,
                InboxSourceType.PDF,
                "  Exam starts May 12  "
        );
        when(inboxItemRepository.save(any(InboxItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InboxItemResponse response = inboxService.capture(request);

        ArgumentCaptor<InboxItem> captor = ArgumentCaptor.forClass(InboxItem.class);
        verify(inboxItemRepository).save(captor.capture());
        InboxItem saved = captor.getValue();

        assertThat(saved.getTitle()).isEqualTo("Semester Exam Notice");
        assertThat(saved.getRawContent()).isEqualTo("Exam starts May 12");
        assertThat(saved.getSpace()).isEqualTo(InboxSpace.EDUCATION);
        assertThat(saved.getSourceType()).isEqualTo(InboxSourceType.PDF);
        assertThat(saved.getStatus()).isEqualTo(InboxStatus.CAPTURED);
        assertThat(response.title()).isEqualTo("Semester Exam Notice");
    }

    @Test
    void listFiltersByStatusWhenStatusIsProvided() {
        InboxItem item = new InboxItem("Exam", InboxSpace.EDUCATION, InboxSourceType.PDF, "Details");
        when(inboxItemRepository.findByStatusOrderByCreatedAtDesc(InboxStatus.CAPTURED))
                .thenReturn(List.of(item));

        List<InboxItemResponse> results = inboxService.list(InboxSpace.EDUCATION, InboxStatus.CAPTURED);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).title()).isEqualTo("Exam");
        verify(inboxItemRepository).findByStatusOrderByCreatedAtDesc(InboxStatus.CAPTURED);
        verifyNoMoreInteractions(inboxItemRepository);
    }

    @Test
    void listReturnsAllNewestFirstWhenNoFiltersProvided() {
        InboxItem item = new InboxItem("Note", InboxSpace.PERSONAL, InboxSourceType.NOTE, "Buy milk");
        when(inboxItemRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(item));

        List<InboxItemResponse> results = inboxService.list(null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).title()).isEqualTo("Note");
        verify(inboxItemRepository).findAllByOrderByCreatedAtDesc();
        verifyNoMoreInteractions(inboxItemRepository);
    }

        @Test
    void listFiltersBySpaceWhenOnlySpaceIsProvided() {
        InboxItem item = new InboxItem("Exam", InboxSpace.EDUCATION, InboxSourceType.PDF, "Details");
        when(inboxItemRepository.findBySpaceOrderByCreatedAtDesc(InboxSpace.EDUCATION))
                .thenReturn(List.of(item));

        List<InboxItemResponse> results = inboxService.list(InboxSpace.EDUCATION, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).space()).isEqualTo(InboxSpace.EDUCATION);
        verify(inboxItemRepository).findBySpaceOrderByCreatedAtDesc(InboxSpace.EDUCATION);
        verifyNoMoreInteractions(inboxItemRepository);
    }
}
