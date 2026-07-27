package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistStrategyModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistStrategyUpdateRequest extends AiAssistStrategyModel {

    @NotNull(message = "id称为空")
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("操作人")
    private Long operatorId;

    @Length(max = 100, message = "备注最多100个字符")
    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("拨打时间")
    private String callTime;

}
