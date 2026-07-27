package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * bpm url
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BpmUrlResp {

    @ApiModelProperty("流程标题")
    private String type;

    @ApiModelProperty("bpm工单链接")
    private String url;
}
