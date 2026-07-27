package cn.caijiajia.aresplus.dto.model.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotaryCallBackEvent extends NotaryEvent implements Serializable {
    private static final long serialVersionUID = -960700028551221085L;

    @ApiModelProperty("公证申请状态 SUCCESS、FAIL")
    private String status;

    @ApiModelProperty("公证申请编号")
    private String notaryNegotiateNo;

    @ApiModelProperty("说明")
    private String description;


}
