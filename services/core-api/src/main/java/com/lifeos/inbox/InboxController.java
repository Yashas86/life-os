package com.lifeos.inbox;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inbox")
public class InboxController {

    private final InboxService inboxService;

    public InboxController(InboxService inboxService) {
        this.inboxService = inboxService;
    }

    @PostMapping
    public ResponseEntity<InboxItemResponse> capture(@Valid @RequestBody CreateInboxItemRequest request) {
        InboxItemResponse created = inboxService.capture(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<InboxItemResponse>> list(
            @RequestParam(required = false) InboxSpace space,
            @RequestParam(required = false) InboxStatus status
    ) {
        return ResponseEntity.ok(inboxService.list(space, status));
    }
}
