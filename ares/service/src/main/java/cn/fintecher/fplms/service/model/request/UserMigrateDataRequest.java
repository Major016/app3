package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.service.user.AbstractUserMigrateDataHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 用户迁移数据请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "UserMigrateDataRequest", description = "用户迁移数据请求")
@Data
public class UserMigrateDataRequest implements Serializable {
    private static final long serialVersionUID = 3501868341298491808L;
    @ApiModelProperty(value = "源头用户名", required = true)
    @NotBlank
    private String sourceUserName;
    @ApiModelProperty(value = "目标用户名", required = true)
    @NotBlank
    private String targetUserName;
    @ApiModelProperty(value = "迁移数据类型")
    private List<AbstractUserMigrateDataHandler.MigrateDataType> migrateDataTypeList;
}
