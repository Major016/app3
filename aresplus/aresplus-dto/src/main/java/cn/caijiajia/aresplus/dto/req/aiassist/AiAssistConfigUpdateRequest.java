package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistConfigModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistConfigUpdateRequest extends AiAssistConfigModel {


    @ApiModelProperty("操作人")
    private Long operatorId;


    @NotNull(message = "队列列表为空")
    @ApiModelProperty("主键")
    private Long id;

}
