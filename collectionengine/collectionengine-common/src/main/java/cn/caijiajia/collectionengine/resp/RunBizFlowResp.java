package cn.caijiajia.collectionengine.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class RunBizFlowResp {

    private int code;

    private String message;

    private String bizSerial;

    private Map<String,Object> facts;
}
