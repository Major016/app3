package cn.caijiajia.collectioncore.domain.exception;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import org.springframework.http.HttpStatus;

public class CjjClientException extends CjjException {

    public CjjClientException() {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_MESSAGE);
    }

    public CjjClientException(Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_MESSAGE, cause);
    }

    public CjjClientException(int httpStatus) {
        super(httpStatus, GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_MESSAGE);
    }

    public CjjClientException(int httpStatus, int code, String message) {
        super(httpStatus, code, message);
    }

    public CjjClientException(int httpStatus, int code, String message, Throwable cause) {
        super(httpStatus, code, message, cause);
    }

    public CjjClientException(int code, String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message);
    }

    public CjjClientException(int code, String message, ErrorLevel errorLevel) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, errorLevel);
    }

    public CjjClientException(int code, String message, String developerMessage) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, developerMessage);
    }

    public CjjClientException(int code, String message, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, cause);
    }

    public CjjClientException(int code, String message, ErrorLevel errorLevel, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, errorLevel, cause);
    }

    public CjjClientException(int code, String message, String developerMessage, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, developerMessage, cause);
    }

    public CjjClientException(int code, String message, String developerMessage, ErrorLevel errorLevel) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, developerMessage, errorLevel);
    }

    public CjjClientException(int code, String message, String developerMessage, ErrorLevel errorLevel, Throwable cause) {
        super(HttpStatus.UNPROCESSABLE_ENTITY.value(), code, message, developerMessage, errorLevel, cause);
    }

}
