package co.istad.restfulemployeeapi.controller;

import co.istad.restfulemployeeapi.dto.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.MediaResponse;
import co.istad.restfulemployeeapi.dto.PageResponse;
import co.istad.restfulemployeeapi.dto.UpdateMediaRequest;
import co.istad.restfulemployeeapi.service.MediaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse createMedia(@Valid @RequestBody CreateMediaRequest request) {
        return service.createMedia(request);
    }

    @GetMapping
    public PageResponse<MediaResponse> getAllMedia(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String fileName,
            @RequestParam(required = false) String contentType
    ) {
        return service.getAllMedia(page, size, sortBy, direction, fileName, contentType);
    }

    @GetMapping("/{id}")
    public MediaResponse getMediaById(@PathVariable Long id) {
        return service.getMediaById(id);
    }

    @PutMapping("/{id}")
    public MediaResponse updateMediaById(@PathVariable Long id,
                                         @Valid @RequestBody UpdateMediaRequest request) {
        return service.updateMediaById(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMediaById(@PathVariable Long id) {
        service.deleteMediaById(id);
    }

}
