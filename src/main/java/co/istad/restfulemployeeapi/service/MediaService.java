package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.dto.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.MediaResponse;
import co.istad.restfulemployeeapi.dto.PageResponse;
import co.istad.restfulemployeeapi.dto.UpdateMediaRequest;

public interface MediaService {

    MediaResponse createMedia(CreateMediaRequest request);

    /**
     * @param fileName    optional, case-insensitive "contains" filter
     * @param contentType optional, case-insensitive exact filter (e.g. image/png)
     */
    PageResponse<MediaResponse> getAllMedia(int page, int size, String sortBy, String direction,
                                            String fileName, String contentType);

    MediaResponse getMediaById(Long id);

    MediaResponse updateMediaById(Long id, UpdateMediaRequest request);

    void deleteMediaById(Long id);

}
