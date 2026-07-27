package cn.caijiajia.themis.dto.req.system;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 法诉分案用户列表查询参数
 * 用于查询指定批次下可参与案件分配���用户列表
 *
 * @author shijianpeng
 * @date 2026-02-03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysLawAllotUserReq extends PageReq {
    private static final long serialVersionUID = 4582284818455344440L;
    @ApiModelProperty(value = "批次号")
    @NotBlank(message = "批次号不能为空")
    private String batchNo;
    @ApiModelProperty(value = "姓名【全模糊查询】")
    private String realName;
    @ApiModelProperty(value = "工号")
    private String employeeNumber;
}