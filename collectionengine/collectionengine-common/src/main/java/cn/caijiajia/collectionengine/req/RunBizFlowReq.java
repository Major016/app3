package cn.caijiajia.collectionengine.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/9/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RunBizFlowReq {
    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial can not null")
    private String bizSerial;

    /**
     * tenant机构
     */
    private String tenant;

    /**
     * uid
     */
    private String uid;

    /**
     * bizKey
     */
    @NotBlank(message = "bizKey can not null")
    private String bizKey;

    /**
     * 扩展信息
     */
    private Map<String,Object> facts;

}
