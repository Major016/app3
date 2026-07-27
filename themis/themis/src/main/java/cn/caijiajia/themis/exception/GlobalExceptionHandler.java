package cn.caijiajia.themis.exception;

import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * GlobalExceptionHandler
 *
 * @author shijianpeng
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Multipart exception handler response entity.
     *
     * @param maxUploadSizeExceededException the max upload size exceeded exception
     * @return the response entity
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> multipartExceptionHandler(MaxUploadSizeExceededException maxUploadSizeExceededException) {
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                ResponseCode.FILE_SIZE_MAX_ERROR.getCode(), ResponseCode.FILE_SIZE_MAX_ERROR.getMsg(),
                maxUploadSizeExceededException.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.UNPROCESSABLE_ENTITY);
    }

}