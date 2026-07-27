package cn.caijiajia.aresplus.dto.req.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * 常量删除
 *
 * @author shijianpeng
 */
@Data
public class ConstantDeleteRequest implements Serializable {
    private static final long serialVersionUID = 7015292226423688953L;
    @NotEmpty(message = "常量Id必传")
    @ApiModelProperty("idList")
    private List<Long> idList;
}
