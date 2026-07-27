package cn.caijiajia.textengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 公共返回类
 * @param <T> T
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "公共返回信息")
public class ResultResp<T> {

    /**
     * 成功默认值
     */
    public static final Integer SUCCESS_CODE = 200;

    private static final String SUCCESS_MSG = "SUCCESS";

    /**
     * 失败默认值
     */
    public static final Integer FAIL_CODE = 500;

    private static final String FAIL_MSG = "FAIL";


    @ApiModelProperty(value = "返回code(200 成功；非200失败)", required = true)
    private Integer code;

    @ApiModelProperty(value = "返回信息(SUCCESS或者其他错误信息)", required = true)
    private String message;

    @ApiModelProperty(value = "是否成功", required = true)
    private Boolean success;

    @ApiModelProperty(value = "返回数据")
    private T data;


    /**
     * 默认成功
     *
     * @param <T> T
     * @return ResultResp<T>
     */
    public static <T> ResultResp<T> success() {
        return ResultResp.<T>builder()
                .code(SUCCESS_CODE)
                .message(SUCCESS_MSG)
                .success(Boolean.TRUE)
                .build();
    }


    /**
     * 成功
     *
     * @param data data
     * @param <T> T
     * @return ResultResp<T>
     */
    public static <T> ResultResp<T> success(T data) {
        return ResultResp.<T>builder()
                .code(SUCCESS_CODE)
                .message(SUCCESS_MSG)
                .success(Boolean.TRUE)
                .data(data)
                .build();
    }

    /**
     * 默认失败
     *
     * @param <T> T
     * @return ResultResp<T>
     */
    public static <T> ResultResp<T> fail() {
        return ResultResp.<T>builder()
                .code(FAIL_CODE)
                .message(FAIL_MSG)
                .success(Boolean.FALSE)
                .build();
    }

    /**
     * 指定返回code&msg失败
     *
     * @param code code
     * @param msg msg
     * @param <T> T
     * @return ResultResp<T>
     */
    public static <T> ResultResp<T> fail(int code, String msg) {
        return ResultResp.<T>builder()
                .code(code)
                .message(msg)
                .success(Boolean.FALSE)
                .build();
    }


    /**
     * 指定返回msg失败
     *
     * @param msg msg
     * @param <T> T
     * @return ResultResp<T>
     */
    public static <T> ResultResp<T> fail(String msg) {
        return ResultResp.<T>builder()
                .code(FAIL_CODE)
                .message(msg)
                .success(Boolean.FALSE)
                .build();
    }

}
