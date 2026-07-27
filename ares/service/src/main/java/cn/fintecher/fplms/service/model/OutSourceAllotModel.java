package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.service.model.response.OutSourceAllotCaseInfoResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**  委外分配模型
 * @Author: chenyuhu
 * @Date: 2021/8/16 15:10
 * @Description:
 */
@Data
public class OutSourceAllotModel implements Serializable {
    private static final long serialVersionUID = -1L;

    @ApiModelProperty("委外公司Id")
    private Long companyId;

    @ApiModelProperty("委外公司名称")
    private String companyName;

    @ApiModelProperty("委外公司code")
    private String companyCode;

    @ApiModelProperty("计划分配比列")
    private BigDecimal  planProportion;

    @ApiModelProperty("分配比列")
    private BigDecimal  allocatedProportion;

    @ApiModelProperty("已分配金额")
    private BigDecimal allocatedAmount = BigDecimal.ZERO;

    @ApiModelProperty("已分配数量")
    private Integer allocatedCount =0;

    @ApiModelProperty("已分配案件的欠款总金额")
    private BigDecimal allocatedUnpaidAmount =BigDecimal.ZERO;

    @ApiModelProperty("此次需要分配的案件数量")
    private Integer needToAllot;

    @ApiModelProperty("分配的客户信息")
    private List<OutSourceAllotCaseInfoResponse> caseInfoResponses = new ArrayList<>();

    @ApiModelProperty("是否满足应分配数量 默认：false  满足为true")
    private Boolean flag = false;

    @ApiModelProperty(value = "机构id")
    private Long deptId;




}
