package example.resumeanalysishelper.common.exception;

import lombok.Getter;
import okhttp3.internal.http2.ErrorCode;

@Getter
public class BusinessException extends RuntimeException {

    public BusinessException(ErrorCode errorCode) {
    }

    public BusinessException(String message) {
        super(message);
    }

}
