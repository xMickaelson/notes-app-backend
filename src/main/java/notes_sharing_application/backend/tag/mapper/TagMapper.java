package notes_sharing_application.backend.tag.mapper;

import notes_sharing_application.backend.tag.dto.response.TagResponse;
import notes_sharing_application.backend.tag.entity.Tag;
import org.springframework.stereotype.Component;

import java.util.function.Function;

@Component
public class TagMapper implements Function<Tag, TagResponse> {
    @Override
    public TagResponse apply(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getName()
        );
    }
}
