package cn.caijiajia.collectionchannel.dto.resp.pressingkey;

import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Pressing key resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /3/30
 */
@ApiModel("施压点查询响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PressingKeyResp {
    @ApiModelProperty("响应码")
    private Integer code;
    @ApiModelProperty("响应消息")
    private String message;
    @ApiModelProperty("数据")
    private Object data;

    /**
     * Success pressing key resp.
     *
     * @param t the t
     * @return the pressing key resp
     */
    public static PressingKeyResp success(Object t) {
        PressingKeyResp pressingKeyResp = new PressingKeyResp();
        pressingKeyResp.setCode(BaseResp.ResponseCode.OK.getCode());
        pressingKeyResp.setMessage(BaseResp.ResponseCode.OK.getMsg());
        pressingKeyResp.setData(t);
        return pressingKeyResp;
    }

    /**
     * Error pressing key resp.
     *
     * @return the pressing key resp
     */
    public static PressingKeyResp error() {
        PressingKeyResp pressingKeyResp = new PressingKeyResp();
        pressingKeyResp.setCode(11001001);
        pressingKeyResp.setMessage("施压点查询异常");
        return pressingKeyResp;
    }
}
