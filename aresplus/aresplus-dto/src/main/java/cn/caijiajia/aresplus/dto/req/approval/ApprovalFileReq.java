package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 获取审批文件请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "获取审批文件请求")
@Data
public class ApprovalFileReq implements Serializable {
    private static final long serialVersionUID = 8119521767654425830L;
    @ApiModelProperty("用户ID")
    @NotNull(message = "用户Id必传")
    private Long userId;
    @ApiModelProperty(value = "审批号")
    @NotBlank(message = "审批号不能为空")
    private String applyNo;
    @ApiModelProperty(value = "文件IdEn")
    @NotBlank(message = "文件Id不能为空")
    private String fileIdEn;
    @ApiModelProperty(value = "Ip", hidden = true)
    private String ip;
}
