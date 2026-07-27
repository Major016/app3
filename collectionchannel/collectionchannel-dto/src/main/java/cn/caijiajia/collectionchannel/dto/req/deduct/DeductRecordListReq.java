package cn.caijiajia.collectionchannel.dto.req.deduct;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 扣款查询列表请求
 *
 * @author shijianpeng
 */
@ApiModel("人工单个用户扣款-前置数据查询")
@Data
@EqualsAndHashCode(callSuper = true)
public class DeductRecordListReq extends PageBaseReq {
    private static final long serialVersionUID = -6089572484280720366L;
    @ApiModelProperty(value = "客户号")
    private List<String> caseNumbers;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "扣款方式")
    private String deductWay;
    @ApiModelProperty(value = "扣款日期-开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deductDateStart;
    @ApiModelProperty(value = "扣款日期-结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deductDateEnd;
    @ApiModelProperty("O系统用户名")
    private List<String> oSystemUserNames;
    @ApiModelProperty("操作人Id")
    private List<Long> operatorIds;
    @ApiModelProperty("操作人")
    private List<String> operatorNames;
}
