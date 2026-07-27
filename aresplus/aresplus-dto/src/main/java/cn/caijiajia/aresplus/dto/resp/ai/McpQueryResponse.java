package cn.caijiajia.aresplus.dto.resp.ai;

import cn.caijiajia.aresplus.domain.bo.call.McpCallRecordBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * MCP 通话查询响应
 * <p>
 * 返回符合条件的通话记录列表,每条记录包含通话详细信息
 *
 * @author system
 * @since 2025/11/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "MCP 通话查询响应")
public class McpQueryResponse {

    /**
     * 响应状态码
     */
    @ApiModelProperty(value = "响应状态码", example = "200")
    private Integer code;

    /**
     * 响应消息
     */
    @ApiModelProperty(value = "响应消息", example = "查询成功")
    private String message;

    /**
     * 通话记录列表
     */
    @ApiModelProperty(value = "通话记录列表")
    private List<McpCallRecordBo> data;

    /**
     * 总记录数
     */
    @ApiModelProperty(value = "总记录数", example = "10")
    private Integer total;



}
