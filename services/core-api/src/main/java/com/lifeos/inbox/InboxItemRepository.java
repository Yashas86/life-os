package com.lifeos.inbox;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxItemRepository extends JpaRepository<InboxItem, UUID> {

    List<InboxItem> findAllByOrderByCreatedAtDesc();

    List<InboxItem> findByStatusOrderByCreatedAtDesc(InboxStatus status);
        List<InboxItem> findBySpaceOrderByCreatedAtDesc(InboxSpace space);
}
