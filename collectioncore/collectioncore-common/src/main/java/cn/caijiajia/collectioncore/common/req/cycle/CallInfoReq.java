package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author pengfeng
 * @date 2024-06-16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallInfoReq {
    @ApiModelProperty(value = "发送手机号")
    List<String> anis;

    @ApiModelProperty(value = "接受手机号")
    List<String> dnis;
}
