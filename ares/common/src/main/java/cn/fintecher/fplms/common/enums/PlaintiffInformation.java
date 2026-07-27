package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: chengyuanbo
 * @Date: 2020-03-24 14:39
 * @Description: 法务立案原告信息（浙江鑫宝行融资担保有限公司、杭州中顺汽车有限公司、哈尔滨云车汽车服务有限公司）
 */
public enum PlaintiffInformation implements EnumMessage {
    @ApiModelProperty("浙江鑫宝行融资担保有限公司")
    ZHEJIANG_XINBAO_BANK,
    @ApiModelProperty("杭州中顺汽车有限公司")
    HANGZHOU_ZHONGSHUN_AUTOMOBILE,
    @ApiModelProperty("哈尔滨云车汽车服务有限公司")
    HARBIN_CLOUD_CAR_SERVICE
}
