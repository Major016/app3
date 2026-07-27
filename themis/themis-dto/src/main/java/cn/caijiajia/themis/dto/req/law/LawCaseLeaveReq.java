package cn.caijiajia.themis.dto.req.law;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * The type Law case leave req.
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "留案请求")
public class LawCaseLeaveReq extends LawCaseInfoQueryReq {
    private static final long serialVersionUID = -7097389021426598539L;
    @ApiModelProperty("留案到期日")
    @NotNull(message = "留案到期日不为空")
    @DateTimeFormat("yyyy-MM-dd")
    private Date entrustDate;

    @ApiModelProperty("留案原因")
    @NotBlank(message = "留案原因不为空")
    private String reason;
}
