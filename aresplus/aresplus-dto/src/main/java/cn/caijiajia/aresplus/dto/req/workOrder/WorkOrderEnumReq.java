package cn.caijiajia.aresplus.dto.req.workOrder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Set;

/**
 * WorkOrderEnumReq
 * @author shijianpeng
 */
@Data
public class WorkOrderEnumReq implements Serializable {
    private static final long serialVersionUID = -7199076156409007793L;
    @ApiModelProperty("Code：LIABLE_STAFF_ID-责任人,SUSPECTED_DARK_INDUSTRY_LABEL-疑似黑产标记,HANDLE_TYPE-处理方式,CLOSURE_TYPE-结案类型")
    @NotEmpty(message = "Code不为空")
    private Set<String> codes;
}