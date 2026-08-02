package notes_sharing_application.backend.tag.service;

import notes_sharing_application.backend.tag.dto.request.CreateTagRequest;
import notes_sharing_application.backend.tag.dto.response.TagResponse;

import java.util.List;

public interface TagService {
    TagResponse create(CreateTagRequest createTagRequest);

    List<TagResponse> getAll();
}
