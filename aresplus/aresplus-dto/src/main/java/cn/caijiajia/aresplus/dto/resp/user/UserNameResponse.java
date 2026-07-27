package cn.caijiajia.aresplus.dto.resp.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 用户名称/真实姓名
 *
 * @author 邱明礼3368
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserNameResponse implements Serializable {
    private static final long serialVersionUID = -7659697046306279389L;
    @ApiModelProperty("用户名称")
    private String userName;

    @ApiModelProperty("真实姓名名称")
    private String realName;
}
