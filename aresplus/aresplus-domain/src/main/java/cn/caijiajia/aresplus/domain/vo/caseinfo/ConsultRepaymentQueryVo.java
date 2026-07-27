package cn.caijiajia.aresplus.domain.vo.caseinfo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 协商还款列表查询
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentQueryVo {
    @ApiModelProperty("客户号")
    private List<String> caseNumbers;
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("渠道客户标识")
    private List<String> channelCustNos;
    @ApiModelProperty("申请人名称")
    private String applyName;
    @ApiModelProperty("案件状态")
    private String caseStatus;
    @ApiModelProperty("协商日期开始时间")
    private Date consultDateBegin;
    @ApiModelProperty("协商日期结束时间")
    private Date consultDateEnd;
    @ApiModelProperty("还款状态")
    private String repayStatus;
    @ApiModelProperty("创建时间开始时间")
    private Date createdAtBegin;
    @ApiModelProperty("创建时间结束时间")
    private Date createdAtEnd;
    @ApiModelProperty("当前用户Id")
    private Long userId;
    @ApiModelProperty("租户Code")
    private String tenantCode;
}
