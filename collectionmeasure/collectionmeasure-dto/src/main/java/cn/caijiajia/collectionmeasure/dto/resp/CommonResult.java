package cn.caijiajia.collectionmeasure.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonResult<T> implements Serializable {
    private static final long serialVersionUID = 3241433485337886L;
    private int code;

    private String message;

    private T data;

    public static CommonResult<?> ok(){
        return CommonResult.builder().code(200).message("操作成功").build();
    }

    public static CommonResult<?> fail(){
        return CommonResult.builder().code(201).message("操作失败").build();
    }

    /**
     * 操作失败
     * @param message msg
     * @return CommonResult
     * @param <T> T
     */
    public static <T> CommonResult<T> fail(String message) {
        return CommonResult.<T>builder().code(201).message(message).build();
    }

    /**
     * 操作失败
     * @param code code
     * @param message msg
     * @return CommonResult
     * @param <T> T
     */
    public static <T> CommonResult<T> fail(int code, String message) {
        return CommonResult.<T>builder().code(code).message(message).build();
    }

    public static <T> CommonResult<T> ok(T data){
        return CommonResult.<T>builder().code(200).message("操作成功").data(data).build();
    }

}
