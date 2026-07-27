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
public class NotaryApplyEvent extends NotaryEvent implements Serializable {

    private static final long serialVersionUID = -1;

    @ApiModelProperty("经办id")
    private Long userId;


}
