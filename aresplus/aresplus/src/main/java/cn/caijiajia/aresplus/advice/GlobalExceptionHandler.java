package cn.caijiajia.aresplus.advice;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/5
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseBody
    public CommonResult multipartExceptionHandler(MaxUploadSizeExceededException maxUploadSizeExceededException){
        return new CommonResult(ErrorResponseConstant.FILE_UPLOAD_SIZE_LIMIT_ERROR_CODE,ErrorResponseConstant.FILE_UPLOAD_SIZE_LIMIT_ERROR_MSG);
    }

}
