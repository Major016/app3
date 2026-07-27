package cn.caijiajia.aresplus.dto.req.user.manage;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 获取调解员证件照请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取调解员证件照请求")
@Data
public class UserIdPhotoReq implements Serializable {
    private static final long serialVersionUID = 7323157323770255146L;
    @ApiModelProperty(value = "用户Id")
    @NotNull(message = "用户Id不为空")
    private Long id;
}
