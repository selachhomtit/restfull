package co.istad.restfulemployeeapi.service;

import co.istad.restfulemployeeapi.domain.Media;
import co.istad.restfulemployeeapi.dto.CreateMediaRequest;
import co.istad.restfulemployeeapi.dto.MediaResponse;
import co.istad.restfulemployeeapi.dto.UpdateMediaRequest;
import co.istad.restfulemployeeapi.mapper.MediaMapper;
import co.istad.restfulemployeeapi.repository.MediaRepository;
import co.istad.restfulemployeeapi.service.impl.MediaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MediaServiceImplTest {

    @Mock
    MediaRepository repository;

    MediaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MediaServiceImpl(repository, Mappers.getMapper(MediaMapper.class));
    }

    private static Media media(long id) {
        Media m = new Media();
        m.setId(id);
        m.setFileName("photo.png");
        m.setContentType("image/png");
        m.setSize(1024L);
        m.setUrl("https://cdn.example.com/photo.png");
        return m;
    }

    @Test
    void create_savesAndReturnsResponse() {
        when(repository.save(any(Media.class))).thenAnswer(inv -> {
            Media m = inv.getArgument(0);
            m.setId(1L);
            return m;
        });

        MediaResponse res = service.createMedia(
                new CreateMediaRequest("photo.png", "image/png", 1024L, "https://cdn.example.com/photo.png"));

        assertThat(res.id()).isEqualTo(1L);
        assertThat(res.fileName()).isEqualTo("photo.png");
        assertThat(res.size()).isEqualTo(1024L);
    }

    @Test
    void getById_notFound_throws404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMediaById(99L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void update_onlyChangesProvidedFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(media(1L)));
        when(repository.save(any(Media.class))).thenAnswer(inv -> inv.getArgument(0));

        MediaResponse res = service.updateMediaById(1L, new UpdateMediaRequest("renamed.png", null, null, null));

        assertThat(res.fileName()).isEqualTo("renamed.png");
        assertThat(res.contentType()).isEqualTo("image/png"); // untouched
        assertThat(res.size()).isEqualTo(1024L);              // untouched
    }

    @Test
    void delete_notFound_throws404AndDeletesNothing() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteMediaById(5L))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void list_rejectsBadPagingAndSortParams() {
        assertThatThrownBy(() -> service.getAllMedia(-1, 10, "id", "asc", null, null))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.getAllMedia(0, 101, "id", "asc", null, null))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.getAllMedia(0, 10, "password", "asc", null, null))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.getAllMedia(0, 10, "id", "sideways", null, null))
                .isInstanceOf(ResponseStatusException.class);
    }
}
