package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 扣款查询列表请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "扣款查询列表请求")
@Data
public class DeductRecordListRequest implements Serializable {
    private static final long serialVersionUID = 5046048015120831434L;
    @ApiModelProperty(value = "客户号")
    private List<String> caseNumbers;
    @ApiModelProperty(value = "客户姓名")
    private String customerName;
    @ApiModelProperty(value = "扣款发起人姓名")
    private List<String> operatorRealNames;
    @ApiModelProperty(value = "扣款方式")
    private String deductWay;
    @ApiModelProperty(value = "扣款日期-开始")
    @DateTimeFormat(pattern = DateUtils.YMDHMS2)
    @NotNull
    private Date deductDateStart;
    @ApiModelProperty(value = "扣款日期-结束")
    @DateTimeFormat(pattern = DateUtils.YMDHMS2)
    @NotNull
    private Date deductDateEnd;
    @ApiModelProperty(value = "页码", required = true)
    @NotNull
    private Integer page;
    @ApiModelProperty(value = "每页大小", required = true)
    @NotNull
    private Integer size;
}
