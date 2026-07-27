package cn.caijiajia.collectioncore.domain.enums.cycle;

import lombok.Getter;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/01
 */
@Getter
public enum QualityCheckCallBackEventEnum {
    AI_CHECK_CALL_BACK("aiCheckCallBackEventImpl"),
    MANUAL_CHECK_CALL_BACK("manualCheckCallBackEventImpl");
    private String beanName;

    QualityCheckCallBackEventEnum(String beanName) {
        this.beanName = beanName;
    }
}
