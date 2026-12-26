package com.lifeos.inbox;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(InboxController.class)
class InboxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InboxService inboxService;

    @Test
    void captureReturns201CreatedWhenRequestIsValid() throws Exception {
        UUID id = UUID.randomUUID();
        InboxItemResponse response = new InboxItemResponse(
                id,
                "Exam Notice",
                InboxSpace.EDUCATION,
                InboxSourceType.PDF,
                "Exam starts May 12",
                InboxStatus.CAPTURED,
                Instant.now(),
                Instant.now()
        );
        when(inboxService.capture(any(CreateInboxItemRequest.class))).thenReturn(response);

        String requestBody = """
                {
                  "title": "Exam Notice",
                  "space": "EDUCATION",
                  "sourceType": "PDF",
                  "rawContent": "Exam starts May 12"
                }
                """;

        mockMvc.perform(post("/api/v1/inbox")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("Exam Notice"))
                .andExpect(jsonPath("$.status").value("CAPTURED"));
    }

    @Test
    void captureReturns400BadRequestWhenTitleIsBlank() throws Exception {
        String requestBody = """
                {
                  "title": "   ",
                  "space": "EDUCATION",
                  "sourceType": "PDF",
                  "rawContent": "Exam starts May 12"
                }
                """;

        mockMvc.perform(post("/api/v1/inbox")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inboxService);
    }

    @Test
    void listReturns200OkAndPassesSpaceQueryParam() throws Exception {
        InboxItemResponse response = new InboxItemResponse(
                UUID.randomUUID(),
                "Exam Notice",
                InboxSpace.EDUCATION,
                InboxSourceType.PDF,
                "Exam starts May 12",
                InboxStatus.CAPTURED,
                Instant.now(),
                Instant.now()
        );
        when(inboxService.list(InboxSpace.EDUCATION, null)).thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/inbox").param("space", "EDUCATION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Exam Notice"))
                .andExpect(jsonPath("$[0].space").value("EDUCATION"));

        verify(inboxService).list(InboxSpace.EDUCATION, null);
    }
}
