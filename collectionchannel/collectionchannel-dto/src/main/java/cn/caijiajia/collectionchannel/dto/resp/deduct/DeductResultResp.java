package cn.caijiajia.collectionchannel.dto.resp.deduct;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 扣款查询响应
 *
 * @author shijianpeng
 */
@ApiModel("扣款查询响应")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductResultResp extends BaseResp {
    private static final long serialVersionUID = 8557363183250485216L;
    @ApiModelProperty(value = "扣款日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deductDate;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "扣款发起金额")
    private BigDecimal deductExpectedAmount;
    @ApiModelProperty(value = "扣款成功金额")
    private BigDecimal deductSuccessAmount;
    @ApiModelProperty(value = "扣款方式")
    private String deductWay;
    @ApiModelProperty(value = "扣款发起人")
    private String operatorName;
    @ApiModelProperty(value = "明细")
    private List<DeductRecordDetailVO> details;
}
