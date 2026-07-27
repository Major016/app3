package cn.caijiajia.collection.constant;

import lombok.Getter;

/**
 * @author changyong
 * @date 2019/5/7 | 1:53 PM
 * @Description: 外包公司list
 */
@Getter
public enum AITaskTypeEnum {
    AIASSIST("AI辅助"),
    AICOOPERATE("AI协催"),
    AIOFFDUTY("排休队列"),
    ;

    private String fullName;

    AITaskTypeEnum( String fullName) {
        this.fullName = fullName;
    }

}
