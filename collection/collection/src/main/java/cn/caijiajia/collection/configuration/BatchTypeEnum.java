package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BatchTypeEnum {

    USER_LABEL("userLabelBatchHandler","用户标签同步"),
    EXTEND_DATA_2_ARES("extendData2AresJob","扩展字段推送至指望");


    private String handlerBeanName;

    private  String desc;
}
