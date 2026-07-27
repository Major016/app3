package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SendMsgRequest {

    @ApiModelProperty("客户号")
    private List<String> caseNumbers;

    @ApiModelProperty("主催：true; 协催：false")
    private Boolean flag;


}
