package cn.caijiajia.collection.bo.outsourcing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExecColGatewayRes {

    // 结果0：失败；1：成功；
    private Integer code;

    // 成功的客户号
    private List<String> succList;
    // 失败的客户号
    private List<String> failList;
    // 调用供应商返回数据
    private Map<String, Object> custParam;

}
