package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class CaseTurnHistoryRequest extends PageRequest {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty("案件属性")
    private String turnProperty;

    @ApiModelProperty("操作开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMin;

    @ApiModelProperty("操作结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtMax;
}
