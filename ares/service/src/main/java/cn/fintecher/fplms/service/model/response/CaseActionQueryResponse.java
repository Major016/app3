package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author: jian.li
 * @Description:
 * @Date 2018/9/29
 */
@Data
public class CaseActionQueryResponse {

    @ApiModelProperty("行动码")
    private String actionCode;
    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("行动码释义")
    private String actionCodeParaphrase;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty("操作人姓名")
    private String operatorRealName;
    @ApiModelProperty("备注")
    private String remark;

}
