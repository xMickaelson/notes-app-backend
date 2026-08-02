package notes_sharing_application.backend.tag.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import notes_sharing_application.backend.tag.dto.request.CreateTagRequest;
import notes_sharing_application.backend.tag.dto.response.TagResponse;
import notes_sharing_application.backend.tag.service.TagServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tags")
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    @Autowired
    private TagServiceImpl tagService;

    @PostMapping
    public ResponseEntity<TagResponse> createTag(
            @Valid @RequestBody CreateTagRequest createTagRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tagService.create(createTagRequest));
    }

    @GetMapping
    public ResponseEntity<List<TagResponse>> getAll() {
        return ResponseEntity.ok(
                tagService.getAll()
        );
    }
}
