package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallNotifyYiXunCancelPhoneReq {


    /**
     * 停催类型，如客户号，流水号
     */
    private String cancelPhoneType;

    /**
     * 具体的停催信息
     */
    private List<String> cancelPhoneList;
}
