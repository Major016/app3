package cn.fintecher.fplms.common.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: jian.li
 * @Description: 用户迷你MODEL
 * @Date 2018/12/19
 */
@Data
public class UserMiniModel implements Serializable {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty(value = "用户ID")
    private Long id;

    @ApiModelProperty(value = "用户姓名")
    private String realName;
}
