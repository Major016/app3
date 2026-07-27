package cn.fintecher.fplms.service.model.request;

import lombok.Data;

import java.util.List;

@Data
public class CustomerContactSaveFeignRequest {
    private String uid;
    /**
     * 来源场景: SOURCE_SCENE_2= 贷后补充联系人
     */
    private String sourceScene;
    /**
     * 来源系统: ares
     */
    private String sourceSystem;

    /**
     * 保存的号码
     */
    private List<CustomerContactInfoSaveRequest> list;
}
