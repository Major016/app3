package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: jian.li
 * @Description: 检查审批流的Response
 * @Date 2018/11/5
 */
@Data
public class CheckCategoryResponse {

    @ApiModelProperty(value = "message")
    private String message;

    @ApiModelProperty(value = "可否继续 0 拒绝 1 提示 2 通过")
    private Integer status;

    private CheckCategoryResponse(String message, Integer status) {
        this.message = message;
        this.status = status;
    }

    /**
     * 拒绝
     *
     * @param message
     * @return
     */
    public static CheckCategoryResponse reject(String message) {
        return new CheckCategoryResponse(message, 0);
    }

    /**
     * 提示
     *
     * @param message
     * @return
     */
    public static CheckCategoryResponse prompt(String message) {
        return new CheckCategoryResponse(message, 1);
    }

    /**
     * 通过
     *
     * @return
     */
    public static CheckCategoryResponse pass() {
        return new CheckCategoryResponse(null, 2);
    }
}
