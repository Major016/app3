package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * AI催记请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "查询AI催记")
@Data
public class AiCallRecordRequest implements Serializable {
    private static final long serialVersionUID = 2224774511523898150L;
    @ApiModelProperty("当前页")
    private Long currentPage;
    @ApiModelProperty("分页大小")
    private Long pageSize;
    @ApiModelProperty("催收开始时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date collectionStartAt;
    @ApiModelProperty("催收结束时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date collectionEndAt;
    @ApiModelProperty("客户号")
    @NotBlank(message = "客户号不为空")
    private String custNo;
    @ApiModelProperty("结果")
    private String collectionStatus;
}
