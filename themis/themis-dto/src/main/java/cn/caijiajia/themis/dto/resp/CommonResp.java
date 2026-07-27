package cn.caijiajia.themis.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * CommonResp
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonResp<T> implements Serializable {
    private static final long serialVersionUID = 3241433485337886L;
    /**
     * 参考
     *
     * @link cn.caijiajia.themis.domain.enums.ResponseCode
     */
    private int code;
    private String message;
    private T data;

    /**
     * Ok common resp.
     *
     * @return the common resp
     */
    public static CommonResp<?> ok() {
        return CommonResp.builder().code(17000200).message("操作成功！").build();
    }

    /**
     * Ok common resp.
     *
     * @param <T>  the type parameter
     * @param data the data
     * @return the common resp
     */
    public static <T> CommonResp<T> ok(T data) {
        return CommonResp.<T>builder().code(17000200).message("操作成功！").data(data).build();
    }

    /**
     * Ok with msg common resp.
     *
     * @param <T>     the type parameter
     * @param message the message
     * @return the common resp
     */
    public static <T> CommonResp<T> okWithMsg(String message) {
        return CommonResp.<T>builder().code(17000200).message(message).build();
    }

    /**
     * Error common resp.
     *
     * @param <T> the type parameter
     * @return the common resp
     */
    public static <T> CommonResp<T> error() {
        return CommonResp.<T>builder().code(17000422).message("操作失败！").build();
    }

    /**
     * Error common resp.
     *
     * @param <T>     the type parameter
     * @param message the message
     * @return the common resp
     */
    public static <T> CommonResp<T> error(String message) {
        return CommonResp.<T>builder().code(17000422).message(message).build();
    }


    /**
     * Error common resp.
     *
     * @param code    代码
     * @param message the message
     * @return the common resp
     */
    public static <T> CommonResp<T> error(Integer code, String message) {
        return CommonResp.<T>builder().code(code).message(message).build();
    }

}
