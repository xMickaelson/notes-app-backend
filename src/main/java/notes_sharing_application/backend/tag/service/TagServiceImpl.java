package notes_sharing_application.backend.tag.service;

import jakarta.transaction.Transactional;
import notes_sharing_application.backend.exception.BadRequestException;
import notes_sharing_application.backend.exception.DuplicateTagException;
import notes_sharing_application.backend.tag.dto.request.CreateTagRequest;
import notes_sharing_application.backend.tag.dto.response.TagResponse;
import notes_sharing_application.backend.tag.entity.Tag;
import notes_sharing_application.backend.tag.mapper.TagMapper;
import notes_sharing_application.backend.tag.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {
    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TagMapper tagMapper;

    @Override
    @Transactional
    public TagResponse create(CreateTagRequest createTagRequest) {

        if (tagRepository.existsByNameIgnoreCase(createTagRequest.name())) {
            throw new DuplicateTagException("Tag Already Exception");
        }

        Tag tag = Tag.builder()
                .name(createTagRequest.name().trim())
                .build();
        return tagMapper.apply(
                tagRepository.save(tag)
        );
    }

    @Override
    public List<TagResponse> getAll() {
        return tagRepository.findAll(Sort.by("name"))
                .stream()
                .map(tagMapper::apply)
                .toList();
    }
}
