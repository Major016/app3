package cn.caijiajia.aresplus.dto.resp.med;

import cn.caijiajia.aresplus.dto.serializer.PriceToYuanSerializer;
import cn.caijiajia.aresplus.dto.vo.system.ResourceVO;
import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 角色权限响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "历史调解案件")
@Data
public class HistoryMedCaseInfoResp implements Serializable {
    private static final long serialVersionUID = -3571685719457047249L;

    @ApiModelProperty(value = "调解案件号")
    private String medNo;

    @ApiModelProperty(value = "申请人姓名")
    private String applyName;

    @ApiModelProperty(value = "调解金额")
    @JSONField(serializeUsing = PriceToYuanSerializer.class)
    private BigDecimal medMoney;

    @ApiModelProperty(value = "调解立案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medFilingDate;

    @ApiModelProperty(value = "调解截至日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medExpiryDate;

    @ApiModelProperty("案件状态描述")
    private String caseStatusDesc;

    @ApiModelProperty("调解受理日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medAcceptDate;

    @ApiModelProperty("调解结果")
    private String medStatus;

    @ApiModelProperty("调解结果描述")
    private String medStatusDesc;

    @ApiModelProperty(value = "调解事由")
    private String medReason;

    @ApiModelProperty(value = "主催")
    private String medOperatorName;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("案件号")
    private String caseNumber;

    @ApiModelProperty("被申请人姓名")
    private String respondentName;
}
