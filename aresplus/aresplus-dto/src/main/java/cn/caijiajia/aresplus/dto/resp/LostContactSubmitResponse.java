package cn.caijiajia.aresplus.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 失联修复报送响应。
 *
 * <p>工作台依赖该对象判断本次是否真正发起报送，以及失败时给出直观提示。</p>
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "失联修复报送响应")
public class LostContactSubmitResponse implements Serializable {
    private static final long serialVersionUID = 916864454676514390L;

    /**
     * 本次请求生成的批次号。
     */
    @ApiModelProperty(value = "批次號")
    private String batchNo;

    /**
     * 当前批次状态，和批次表、明细表中的状态保持一致。
     */
    @ApiModelProperty(value = "報送狀態: PROCESSING-報送中, SUCCESS-報送成功, FAILED-報送失敗")
    private String status;

    /**
     * 返回给工作台的提示文案。
     */
    @ApiModelProperty(value = "消息提示")
    private String message;

    /**
     * 是否实际报送成功。
     */
    @ApiModelProperty(value = "是否成功")
    private Boolean success;
}
