package cn.caijiajia.aresplus.dto.resp.workbech;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 风险调额信息搜索项数据
 *
 * @author shijianpeng
 */
@Data
public class RiskAdjustAmountFieldConfigResponse implements Serializable {
    private static final long serialVersionUID = 357115424274985331L;
    @ApiModelProperty("账户类型")
    private List<DictDTO> businessTypes;
    @ApiModelProperty("调额场景")
    private List<DictDTO> scenes;
    @ApiModelProperty("调整额度类型")
    private List<DictDTO> adjustLimitTypes;
}

