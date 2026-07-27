package cn.fintecher.fplms.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendOfflineDeadTimeDTO {

    @ApiModelProperty("小时")
    Integer hour;

    @ApiModelProperty("分钟")
    Integer minute;


}
