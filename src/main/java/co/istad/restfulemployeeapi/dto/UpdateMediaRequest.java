package co.istad.restfulemployeeapi.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * All fields are optional: only the non-null fields are applied.
 */
public record UpdateMediaRequest(

        @Pattern(regexp = ".*\\S.*", message = "File name must not be blank")
        @Size(max = 255, message = "File name must not exceed 255 characters")
        String fileName,

        @Size(max = 100, message = "Content type must not exceed 100 characters")
        @Pattern(regexp = "^[\\w.+-]+/[\\w.+-]+$", message = "Content type must look like 'image/png'")
        String contentType,

        @PositiveOrZero(message = "Size must not be negative")
        Long size,

        @Pattern(regexp = ".*\\S.*", message = "URL must not be blank")
        @Size(max = 2048, message = "URL must not exceed 2048 characters")
        String url

) {
}
