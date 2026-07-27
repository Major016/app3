package cn.caijiajia.collectionchannel.dto.req.repay;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 还款交易明细
 *
 */
@ApiModel("还款交易明细请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductBillReq extends PageBaseReq {
    private static final long serialVersionUID = 7072617308684636687L;

    @ApiModelProperty("查询时间范围起始")
    private Date timeStart;

    @ApiModelProperty("查询时间范围截止")
    private Date timeEnd;

    @ApiModelProperty("流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("流水号list，repayApplyNo参数为空时有效，有效时分页相关参数无效")
    private List<String> repayApplyNoList;
}
