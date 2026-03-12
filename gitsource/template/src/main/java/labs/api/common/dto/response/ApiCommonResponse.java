package labs.api.common.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ApiCommonResponse", description = "공통 API Response")
public class ApiCommonResponse<T> {

    @Schema(description = "성공 여부", example = "true")
    private final boolean success;

    @Schema(description = "응답 코드", example = "200")
    private final int code;

    @Schema(description = "메시지", example = "성공")
    private final String message;

    @Schema(description = "응답 시간")
    private final LocalDateTime timestamp;

    @Schema(description = "데이터")
    private final T data;

    public static <T> ApiCommonResponse<T> success(String message, T data) {
        return new ApiCommonResponse<>(true, 200, message, LocalDateTime.now(), data);
    }

    public static <T> ApiCommonResponse<T> success(T data) {
        return new ApiCommonResponse<>(true, 200, "성공", LocalDateTime.now(), data);
    }

    public static <T> ApiCommonResponse<T> error(int code, String message) {
        return new ApiCommonResponse<>(false, code, message, LocalDateTime.now(), null);
    }
}
