package cn.caijiajia.aresplus.dto.req.loan;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class LoanRequest extends PageRequest {
    private static final long serialVersionUID = -5497947174379604895L;
    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("排序")
    private List<String> sorts;
}
