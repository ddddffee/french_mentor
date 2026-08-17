package com.frenchmentor.rag;

import com.frenchmentor.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rag")
public class RagController {
    private final RagSearchService searchService;

    public RagController(RagSearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public ApiResponse<RagResponses.SearchResponse> search(@Valid @RequestBody RagRequests.SearchRequest request) {
        return ApiResponse.ok(searchService.search(request));
    }
}
