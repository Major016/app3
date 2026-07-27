package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallNotifyYiXunCancelPhoneResp {

    /**
     * 返回结果，0表示成功
     */
    private String resultCode;

    /**
     * 返回结果描述
     */
    private String message;
}
