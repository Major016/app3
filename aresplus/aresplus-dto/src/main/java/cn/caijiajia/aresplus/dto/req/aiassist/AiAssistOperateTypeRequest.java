package cn.caijiajia.aresplus.dto.req.aiassist;

import cn.caijiajia.aresplus.dto.model.AiAssistStrategyModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiAssistOperateTypeRequest{

    @ApiModelProperty("userid")
    private Long userId;

    @ApiModelProperty("组织类型")
    private String deptType;




}
