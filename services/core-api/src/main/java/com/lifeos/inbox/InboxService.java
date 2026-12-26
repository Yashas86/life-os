package com.lifeos.inbox;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InboxService {

    private final InboxItemRepository inboxItemRepository;

    public InboxService(InboxItemRepository inboxItemRepository) {
        this.inboxItemRepository = inboxItemRepository;
    }

    @Transactional
    public InboxItemResponse capture(CreateInboxItemRequest request) {
        InboxItem item = new InboxItem(
                request.title().trim(),
                request.space(),
                request.sourceType(),
                request.rawContent().trim()
        );
        InboxItem savedItem = inboxItemRepository.save(item);
        return InboxItemResponse.from(savedItem);
    }

    @Transactional(readOnly = true)
    public List<InboxItemResponse> list(InboxSpace space, InboxStatus status) {
        List<InboxItem> items;
        if (status != null) {
            items = inboxItemRepository.findByStatusOrderByCreatedAtDesc(status);
         } else if (space != null) {
            items = inboxItemRepository.findBySpaceOrderByCreatedAtDesc(space);
         }
        else {
            items = inboxItemRepository.findAllByOrderByCreatedAtDesc();
        }
        return items.stream()
                .map(InboxItemResponse::from)
                .toList();
    }
}
