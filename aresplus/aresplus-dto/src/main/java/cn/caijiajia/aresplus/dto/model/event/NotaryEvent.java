package cn.caijiajia.aresplus.dto.model.event;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotaryEvent implements Serializable {

    private static final long serialVersionUID = -5341996983234255322L;

    @ApiModelProperty("流水号-日志打印使用")
    public String bizSerialNo;

    @ApiModelProperty("协商还款业务流水号")
    public String negotiateNo;

}
