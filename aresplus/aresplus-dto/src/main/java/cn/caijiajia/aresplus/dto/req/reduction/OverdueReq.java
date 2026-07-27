package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 过期请求
 *
 * @author shijianpeng
 */
@Data
public class OverdueReq implements Serializable {
    private static final long serialVersionUID = -6852959585190068212L;
    @ApiModelProperty(value = "减免申请IdList")
    @NotEmpty(message = "减免申请IdList不能为空")
    private List<Long> idList;
}
