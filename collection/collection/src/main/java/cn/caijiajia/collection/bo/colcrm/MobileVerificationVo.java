package cn.caijiajia.collection.bo.colcrm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MobileVerificationVo {

    private String supplier; // 供应商
    private Long requestTime; // 请求时间
    private String responseCode; // 返回码
    private String responseMsg; // 返回话术
    private String bizType; // 业务类型
}
