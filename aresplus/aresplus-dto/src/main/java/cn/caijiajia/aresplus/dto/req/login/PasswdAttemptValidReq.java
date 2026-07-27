package cn.caijiajia.aresplus.dto.req.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PasswdAttemptValidReq implements Serializable {
    private static final long serialVersionUID = -3602302940682447735L;
    @ApiModelProperty("用户名")
    private String userName;
}
