package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author liuyafei
 */
@Data
@AllArgsConstructor
public class ResultDto<T> {


    public static final Integer CODE_SUCCESS = 200;

    public static final String MESSAGE_SUCCESS = "success";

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
}
