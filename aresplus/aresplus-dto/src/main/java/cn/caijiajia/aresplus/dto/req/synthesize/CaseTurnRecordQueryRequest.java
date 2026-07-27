package cn.caijiajia.aresplus.dto.req.synthesize;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseTurnRecordQueryRequest extends PageRequest {

    private static final long serialVersionUID = 2051366182441751252L;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("案件属性")
    private String turnProperty;

    @ApiModelProperty("操作开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;

    @ApiModelProperty("操作结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;

}
