package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSupplementRequest {

    @ApiModelProperty("常量code")
    private String paramCode;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("联系人ID")
    private List<Long> contId;


}
