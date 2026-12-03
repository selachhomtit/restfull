package co.istad.restfulemployeeapi.mapper;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.MediaResponse;
import co.istad.restfulemployeeapi.dto.UpdateMediaRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MediaMapper {

    MediaResponse toResponse(Media media);

    Media fromCreateMediaRequest(CreateMediaRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Media media, UpdateMediaRequest request);

}
