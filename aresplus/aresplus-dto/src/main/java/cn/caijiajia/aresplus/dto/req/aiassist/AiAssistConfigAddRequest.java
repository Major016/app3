package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistConfigModel;
import cn.caijiajia.aresplus.dto.model.AiAssistStrategyModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistConfigAddRequest extends AiAssistConfigModel {


    @ApiModelProperty("操作人")
    private Long operatorId;



}
