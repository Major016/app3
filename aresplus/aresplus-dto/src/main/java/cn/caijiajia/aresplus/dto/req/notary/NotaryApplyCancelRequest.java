package cn.caijiajia.aresplus.dto.req.notary;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotaryApplyCancelRequest {


    @ApiModelProperty("申请业务ID")
    private String busId;


}
