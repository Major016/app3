package cn.caijiajia.aresplus.dto.resp.workOrder;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 工单发起响应
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单发起响应")
@Data
public class WorkOrderCreateResp implements Serializable {
    private static final long serialVersionUID = -3678282879825787567L;
}
