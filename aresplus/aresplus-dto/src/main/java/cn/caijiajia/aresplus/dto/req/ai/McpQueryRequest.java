package cn.caijiajia.aresplus.dto.req.ai;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * MCP 通话查询请求
 * <p>
 * 用于查询入催客户的通话记录,支持按时间范围、通话时长、电话码等条件过滤
 *
 * @author system
 * @since 2025/11/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "MCP 通话查询请求")
public class McpQueryRequest {

    /**
     * 入催客户UID
     */
    @ApiModelProperty(value = "入催客户UID", required = true, example = "123456")
    @NotBlank(message = "入催客户UID不能为空")
    private String uid;

    /**
     * 查询通话的时间范围(天数)
     * <p>
     * 按照自然日圈定范围,例如: 11月28日11:00:00 传入"3",
     * 则查询"拨打时间"在 11月26日00:00:00~11月28日23:59:59 的通话
     * 取值范围: [1, 30]
     */
    @ApiModelProperty(value = "查询通话的时间范围(天数)", required = true, example = "3", notes = "支持输入[1,30]的正整数")
    @NotNull(message = "天数不能为空")
    @Min(value = 1, message = "天数最小为1")
    @Max(value = 30, message = "天数最大为30")
    private Integer days;

    /**
     * 查询通话条数的上限
     * <p>
     * 查询的结果按照"拨打时间"降序排序,取距离当前时间最新的N条
     * 取值范围: [1, 100]
     */
    @ApiModelProperty(value = "查询通话条数的上限", required = true, example = "10", notes = "支持输入[1,100]的正整数")
    @NotNull(message = "条数不能为空")
    @Min(value = 1, message = "条数最小为1")
    @Max(value = 100, message = "条数最大为100")
    private Integer limit;

    /**
     * 通话时长的下限(秒)
     * <p>
     * 查询通话时长大于等于该值的通话,以秒为单位
     */
    @ApiModelProperty(value = "通话时长的下限(秒)", required = true, example = "5", notes = "查询通话时长大于等于该值的通话")
    @NotNull(message = "通话时长不能为空")
    @Min(value = 0, message = "通话时长不能为负数")
    private Integer duration;

    /**
     * 电话码列表
     * <p>
     * 查询对应电话码的通话,非必传,不传时返回所有电话码的通话,不对电话码做过滤
     * 例如: ['三方转告','本人承诺还款']
     */
    @ApiModelProperty(value = "电话码列表", example = "[\"三方转告\",\"本人承诺还款\"]", notes = "非必传,不传时返回所有电话码的通话")
    private List<String> phoneCodes;
}
