package cn.caijiajia.aresplus.dto.common;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * QAWorkOrderDTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QAWorkOrderDTO {

    @ApiModelProperty("话务流水号")
    private String callId;

    @ApiModelProperty("渠道 GENESYS、WORKPHONE")
    private String channel;

    @ApiModelProperty("推送循环质检会话流水号 bpmNo")
    private String sourceId;

    @ApiModelProperty("会话类型")
    private String sessionType;

    @ApiModelProperty("用户名")
    private String staffUserName;

    @ApiModelProperty("流程质检项")
    private List<String> processList;

    @ApiModelProperty("语义点")
    private List<String> labelList;

}
