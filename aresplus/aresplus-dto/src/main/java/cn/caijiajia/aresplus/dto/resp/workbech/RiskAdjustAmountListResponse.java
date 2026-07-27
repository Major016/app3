package cn.caijiajia.aresplus.dto.resp.workbech;

import cn.caijiajia.aresplus.dto.common.Constants;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 风险调额信息数据
 *
 * @author shijianpeng
 */
@Data
public class RiskAdjustAmountListResponse implements Serializable {
    private static final long serialVersionUID = -592989027606281497L;
    @ApiModelProperty("调额时间")
    @JSONField(format = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date createdAt;
    @ApiModelProperty("账户类型")
    private String businessType;
    @ApiModelProperty("调整方向")
    private String changeType;
    @ApiModelProperty("调整后额度")
    private BigDecimal limit;
    @ApiModelProperty("调额场景")
    private String scene;
    @ApiModelProperty("调整额度类型")
    private String adjustLimitType;
    @ApiModelProperty("额度到期日")
    private String dueDate;
}
