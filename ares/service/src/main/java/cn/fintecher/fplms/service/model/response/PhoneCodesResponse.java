package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhoneCodesResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("电话码")
    private String phoneCode;

    @ApiModelProperty("电话码释义")
    private String phoneCodeParaphrase;

    @ApiModelProperty("电话码")
    private String telephoneCode;

    @ApiModelProperty("优先级")
    private String priority;


}
