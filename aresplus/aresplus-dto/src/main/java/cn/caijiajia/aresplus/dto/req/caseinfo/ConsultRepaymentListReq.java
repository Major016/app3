package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 协商还款列表查询接口
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ConsultRepaymentListReq extends PageRequest {
    private static final long serialVersionUID = 205122618144975352L;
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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date consultDateBegin;
    @ApiModelProperty("协商日期结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date consultDateEnd;
    @ApiModelProperty("还款状态")
    private String repayStatus;
    @ApiModelProperty("创建时间开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtBegin;
    @ApiModelProperty("创建时间结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
