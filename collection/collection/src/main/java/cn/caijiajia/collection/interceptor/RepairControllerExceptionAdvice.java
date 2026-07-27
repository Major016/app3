package cn.caijiajia.collection.interceptor;

import cn.caijiajia.collection.form.CommonResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author xun.wang
 */
@Slf4j
@RestControllerAdvice(basePackages = "cn.caijiajia.collection.controller.repair")
public class RepairControllerExceptionAdvice {

	
	@ExceptionHandler( {Throwable.class ,Exception.class , RuntimeException.class} )
	protected <T> CommonResp<T> handleException(Throwable e)
	{
		CommonResp<T> resp = CommonResp.failure();
							
		//++++++ MethodArgumentNotValidException
		if (e instanceof MethodArgumentNotValidException) {
			resp.setMessage(((MethodArgumentNotValidException)e).getBindingResult()
					.getAllErrors().get(0).getDefaultMessage());
			log.warn(">>>参数不合法",e);
			return resp;
		} else if (e instanceof HttpMediaTypeNotSupportedException) {
			resp.setMessage("检查头部协议,协议不对");
			log.warn(">>>请求协议不对",e);
			return resp;
		} else if (e instanceof HttpRequestMethodNotSupportedException) {
			resp.setMessage(((HttpRequestMethodNotSupportedException)e).getMessage());
			log.warn(">>>请求协议不对",e);
			return resp;
		} else if (e instanceof HttpMediaTypeNotAcceptableException) {
			resp.setMessage("检查接口,参数少了");
			log.warn(">>>请求参数少了",e);
			return resp;
		}else if (e instanceof BindException) {
			FieldError error = ((BindException) e).getFieldErrors().get(0);
//			outDto.setMessage(String.format("%s_%s", new Object[] {error.getField(),
//					error.getDefaultMessage()}));
			resp.setMessage(error.getDefaultMessage());
			log.warn(">>>请求参数少了",e);
		}
		log.error(">>>>调用接口出错啦!" , e);
		return resp;

	}

}
