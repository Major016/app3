package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户迁移数据响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "UserMigrateDataResponse", description = "用户迁移数据响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserMigrateDataResponse implements Serializable {
    private static final long serialVersionUID = -1296246398050200757L;
    @ApiModelProperty(value = "结果:200 成功, 失败则是响应全局错误提示")
    private int code;
}
