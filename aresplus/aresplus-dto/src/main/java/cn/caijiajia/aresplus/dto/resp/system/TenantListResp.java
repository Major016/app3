package cn.caijiajia.aresplus.dto.resp.system;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 租户列表响应
 *
 * @author shijianpeng
 */
@Data
public class TenantListResp {
    @ApiModelProperty("租户代码")
    private String code;
    @ApiModelProperty("租户名称")
    private String name;
    @ApiModelProperty("业务类型")
    private String type;
    @ApiModelProperty("集成方式")
    private String integrationMode;
    @ApiModelProperty("更新人")
    private String updatedBy;
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty("租户状态")
    private String status;
}