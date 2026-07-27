package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 9:32 2021/1/14
 */

@Data
public class CaseNumberListRequest {
    @ApiModelProperty(value = "账户号集合")
    private List<String> caseNumbers;
}
