package cn.caijiajia.collectionmeasure.dto.resp;

import cn.caijiajia.collectionmeasure.dto.req.PerformComparisonRatioReq;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/21 16:03
 */
@Data
public class ComparisonInfoResp {

    @ApiModelProperty("主键")
    @NotNull
    private Long id;

    @ApiModelProperty("对照名称")
    @NotNull
    private String comparisonName;

    @ApiModelProperty("对照code")
    private String comparisonCode;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("操作时间")
    @JSONField( format= "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty("对照系数")
    @NotNull
    private List<PerformComparisonRatioReq> ratios;

    @ApiModelProperty("业务线")
    private String tenantCode;

    @ApiModelProperty("业务线描述")
    private String tenantCodeDesc;

}
