package example.resumeanalysishelper.pojo.result;

import example.resumeanalysishelper.constant.StatusCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Schema(description = "全局统一响应体")
@Getter
public class Result<T> {

    @Schema(description = "状态码")
    private final int code;

    @Schema(description = "返回消息")
    private final String message;

    @Schema(description = "响应数据")
    private final T data;

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ========== 成功响应 ==========

    public static <T> Result<T> success() {
        return new Result<>(StatusCode.SUCCESS, "success", null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(StatusCode.SUCCESS, "success", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(StatusCode.SUCCESS, message, data);
    }

    // ========== 失败响应 ==========

    public static <T> Result<T> error(String message) {
        return new Result<>(StatusCode.SERVER_ERROR, message, null);
    }

    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

}
