package cn.caijiajia.collectioncore.common.resp;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 9:42
 */

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Author:duanchengmin
 * @Date:2021/07/08
 */
@Data
@AllArgsConstructor
public class ResultDto<T> {


    public static final Integer CODE_SUCCESS = 200;

    public static final String MESSAGE_SUCCESS = "success";

    public static final Integer CODE_FAIL = -1;

    public static final String MESSAGE_FAIL = "fail";

    public ResultDto() {
        this.code = CODE_SUCCESS;
        this.message = MESSAGE_SUCCESS;
    }

    public ResultDto(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 返回业务码
     */
    @ApiModelProperty("返回业务码,200代表成功，其他均为失败，具体CODE含义参考具体接口的文档")
    public Integer code;

    /**
     * 返回业务码对应的表述信息
     */
    @ApiModelProperty("返回业务码对应的表述信息")
    public String message;

    /**
     * 返回数据
     */
    @ApiModelProperty("返回数据")
    public T data;

    public ResultDto setData(T data) {
        this.data = data;
        return this;
    }

    public boolean isSuccess(){
        return ResultDto.CODE_SUCCESS.equals(code);
    }

    public static ResultDto fail(){
        return new ResultDto(CODE_FAIL,MESSAGE_FAIL);
    }

    /**
     * 成功报文
     * @param data 数据
     * @param <T> 泛型
     * @return 响应结果
     */
    public static <T> ResultDto<T> success(T data){
        return new ResultDto<>(CODE_SUCCESS, MESSAGE_SUCCESS, data);
    }

    /**
     * 失败报文
     * @param code 状态码
     * @param message 提示信息
     * @param <T> 泛型
     * @return 响应结果
     */
    public static <T> ResultDto<T> fail(Integer code, String message){
        return new ResultDto<>(code, message);
    }
}