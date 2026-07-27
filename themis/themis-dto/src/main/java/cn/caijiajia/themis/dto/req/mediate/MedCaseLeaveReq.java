package cn.caijiajia.themis.dto.req.mediate;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 调解留案请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class MedCaseLeaveReq extends MediateCaseInfoQueryReq {
    private static final long serialVersionUID = -5052121877094559805L;
    @ApiModelProperty("调解留案日期")
    @DateTimeFormat(value = "yyyy-MM-dd")
    @NotNull(message = "请选择留案日期")
    private Date medLeaveDate;
    @ApiModelProperty("留案说明")
    @NotBlank(message = "请填写留案说明")
    private String reason;
}
