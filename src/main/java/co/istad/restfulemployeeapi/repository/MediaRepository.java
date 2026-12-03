package co.istad.restfulemployeeapi.repository;

import co.istad.restfulemployeeapi.domain.Media;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// JpaSpecificationExecutor lets the service combine optional filters (fileName, contentType) with paging
public interface MediaRepository extends JpaRepository<Media, Long>, JpaSpecificationExecutor<Media> {
}
