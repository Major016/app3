package cn.caijiajia.aresplus.dto.req.workbech;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 风险调额信息数据
 *
 * @author shijianpeng
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RiskAdjustAmountRequest extends PageRequest {
    private static final long serialVersionUID = 8567532561883875265L;
    @NotNull
    @ApiModelProperty("客户Uid")
    private String uid;
    @ApiModelProperty("调额时间-开始")
    @DateTimeFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date beginTime;
    @ApiModelProperty("调额时间-结束")
    @DateTimeFormat(pattern = Constants.YYYY_MM_DD_HH_MM_SS)
    private Date endTime;
    @ApiModelProperty("账户类型")
    private List<String> businessTypes;
    @ApiModelProperty("调额场景")
    private List<String> scenes;
    @ApiModelProperty("调整额度类型")
    private List<String> types;
}
