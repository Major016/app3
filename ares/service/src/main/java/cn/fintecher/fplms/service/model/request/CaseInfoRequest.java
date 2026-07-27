package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author tzl
 * @Date 2021/7/19 19:15
 * @Desc
 */
@Data
public class CaseInfoRequest {

    @ApiModelProperty(value = "客户号集合")
    private List<String> caseNumbers;
}
