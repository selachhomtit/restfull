package co.istad.restfulemployeeapi.service.impl;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.MediaResponse;
import co.istad.restfulemployeeapi.dto.PageResponse;
import co.istad.restfulemployeeapi.dto.UpdateMediaRequest;
import co.istad.restfulemployeeapi.mapper.MediaMapper;
import co.istad.restfulemployeeapi.repository.MediaRepository;
import co.istad.restfulemployeeapi.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MediaServiceImpl implements MediaService {

    static final int MAX_PAGE_SIZE = 100;
    static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "fileName", "contentType", "size", "createdAt", "updatedAt");

    private final MediaRepository mediaRepository;
    private final MediaMapper mediaMapper;

    @Transactional
    @Override
    public MediaResponse createMedia(CreateMediaRequest request) {
        Media media = mediaMapper.fromCreateMediaRequest(request);
        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Override
    public PageResponse<MediaResponse> getAllMedia(int page, int size, String sortBy, String direction,
                                                   String fileName, String contentType) {

        if (page < 0) {
            throw badRequest("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw badRequest("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw badRequest("Cannot sort by '%s'. Allowed: %s"
                    .formatted(sortBy, SORTABLE_FIELDS.stream().sorted().toList()));
        }

        Sort.Direction dir;
        try {
            dir = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException e) {
            throw badRequest("Sort direction must be 'asc' or 'desc'");
        }

        // secondary sort on id keeps page boundaries stable when sortBy values tie
        Sort sort = Sort.by(dir, sortBy).and(Sort.by(Sort.Direction.ASC, "id"));
        PageRequest pageable = PageRequest.of(page, size, sort);

        Specification<Media> spec = Specification.allOf(
                hasFileNameContaining(fileName),
                hasContentType(contentType)
        );

        Page<MediaResponse> result = mediaRepository.findAll(spec, pageable)
                .map(mediaMapper::toResponse);

        return PageResponse.of(result);
    }

    @Override
    public MediaResponse getMediaById(Long id) {
        return mediaMapper.toResponse(getById(id));
    }

    @Transactional
    @Override
    public MediaResponse updateMediaById(Long id, UpdateMediaRequest request) {
        Media media = getById(id);

        // null fields in the request are ignored by the mapper (partial update)
        mediaMapper.updateEntity(media, request);

        return mediaMapper.toResponse(mediaRepository.save(media));
    }

    @Transactional
    @Override
    public void deleteMediaById(Long id) {
        if (!mediaRepository.existsById(id)) {
            throw notFound(id);
        }
        mediaRepository.deleteById(id);
    }

    // ---- helpers ----

    private Media getById(Long id) {
        return mediaRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    private static ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Media with id %d has not been found".formatted(id));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static Specification<Media> hasFileNameContaining(String fileName) {
        return (root, query, cb) -> {
            if (fileName == null || fileName.isBlank()) {
                return null; // no filter
            }
            String pattern = "%" + escapeLike(fileName.trim().toLowerCase(Locale.ROOT)) + "%";
            return cb.like(cb.lower(root.get("fileName")), pattern, '\\');
        };
    }

    private static Specification<Media> hasContentType(String contentType) {
        return (root, query, cb) -> {
            if (contentType == null || contentType.isBlank()) {
                return null;
            }
            return cb.equal(cb.lower(root.get("contentType")), contentType.trim().toLowerCase(Locale.ROOT));
        };
    }

    // treat % and _ typed by the client as literal characters
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

}
