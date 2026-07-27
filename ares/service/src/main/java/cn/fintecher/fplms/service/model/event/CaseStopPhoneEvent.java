package cn.fintecher.fplms.service.model.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 联系人号码停催事件对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseStopPhoneEvent implements Serializable {

    private static final long serialVersionUID = -1;

    @ApiModelProperty("联系人id")
    private Long conId;

    @ApiModelProperty("客户号")
    private String caseNumber;


}
