package co.istad.restfulemployeeapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateMediaRequest(

        @NotBlank(message = "File name is required")
        @Size(max = 255, message = "File name must not exceed 255 characters")
        String fileName,

        @NotBlank(message = "Content type is required")
        @Size(max = 100, message = "Content type must not exceed 100 characters")
        @Pattern(regexp = "^[\\w.+-]+/[\\w.+-]+$", message = "Content type must look like 'image/png'")
        String contentType,

        @NotNull(message = "Size is required")
        @PositiveOrZero(message = "Size must not be negative")
        Long size,

        @NotBlank(message = "URL is required")
        @Size(max = 2048, message = "URL must not exceed 2048 characters")
        String url

) {
}
