package cn.caijiajia.aresplus.dto.resp.workOrder;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * WorkOrderEnumResp
 * @author shijianpeng
 */
@Data
public class WorkOrderEnumResp {
    @ApiModelProperty("枚举")
    private Map<String, List<DictDTO>> enums;
}