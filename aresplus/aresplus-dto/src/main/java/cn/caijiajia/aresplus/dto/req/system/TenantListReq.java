package cn.caijiajia.aresplus.dto.req.system;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 租户列表请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TenantListReq extends PageRequest {
    private static final long serialVersionUID = 7743930247411148415L;
    @ApiModelProperty("租户名称")
    private String name;
    @ApiModelProperty("租户状态")
    private String status;
    @ApiModelProperty("业务类型")
    private String type;
    @ApiModelProperty("更新时间-开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtStart;
    @ApiModelProperty("更新时间-结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAtEnd;
}