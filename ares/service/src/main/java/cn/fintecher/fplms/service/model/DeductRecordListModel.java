package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 扣款查询列表
 *
 * @author shijianpeng
 */
@ApiModel(description = "扣款查询列表")
@Data
public class DeductRecordListModel implements Serializable {
    private static final long serialVersionUID = -56962375017370277L;
    @ApiModelProperty("扣款日期")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date deductDate;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("客户姓名")
    private String customerName;
    @ApiModelProperty("扣款发起金额")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal deductExpectedAmount;
    @ApiModelProperty("扣款成功金额")
    @JSONField(serializeUsing = PriceSerializer.class)
    private BigDecimal deductSuccessAmount;
    @ApiModelProperty("扣款方式")
    private String deductWay;
    @ApiModelProperty("扣款发起人姓名")
    private String operatorRealName;
    @ApiModelProperty("明细")
    private List<DeductRecordDetailModel> details;
}
