package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author ydeng
 * @version 1.0
 * @date 2021/9/22 13:54
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserBaseInfoResponse {
    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("员工用户名")
    private String staffUserName;

    @ApiModelProperty("员工姓名")
    private String staffRealName;

    @ApiModelProperty("员工用户名")
    private String staffNumber;
}
