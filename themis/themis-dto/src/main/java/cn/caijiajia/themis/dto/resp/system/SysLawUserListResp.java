package cn.caijiajia.themis.dto.resp.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 法诉案件分配用户列表响应
 * 返回可用于案件分配的用户信息,包括用户基本信息和分案系数
 *
 * @author shijianpeng
 * @date 2026-02-03
 */
@Data
public class SysLawUserListResp {
    @ApiModelProperty("主键")
    private Long id;
    @ApiModelProperty("姓名")
    private String realName;
    @ApiModelProperty("工号")
    private String employeeNumber;
    @ApiModelProperty("模块描述")
    private String moduleDesc;
    @ApiModelProperty("分案开关描述")
    private String caseSwitchDesc;
    @ApiModelProperty("分案系数")
    private BigDecimal proportion;
    @ApiModelProperty("状态描述")
    private String userStatusDesc;
}