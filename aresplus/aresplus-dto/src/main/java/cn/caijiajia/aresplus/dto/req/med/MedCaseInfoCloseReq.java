package cn.caijiajia.aresplus.dto.req.med;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 调解案件
 * @author qml
 */
@Data
public class MedCaseInfoCloseReq implements Serializable {
    private static final long serialVersionUID = 4612850187458645070L;

    @ApiModelProperty("调解结果")
    @NotEmpty(message = "调解结果不能为空")
    private String medStatus;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("结案结果")
    @NotEmpty(message = "结案说明不能为空")
    private String resolvedMsg;

    @ApiModelProperty("案件号")
    @NotEmpty(message = "案件号不能为空")
    private String medNo;
}
