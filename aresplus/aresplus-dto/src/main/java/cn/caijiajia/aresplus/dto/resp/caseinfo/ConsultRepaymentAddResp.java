package cn.caijiajia.aresplus.dto.resp.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 协商还款新增返回
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentAddResp {
    @ApiModelProperty("是否存在自动留案情况:Y-是，N-否")
    private String autoLeaveCase;
    @ApiModelProperty("调解留案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date medLeaveDate;
}
