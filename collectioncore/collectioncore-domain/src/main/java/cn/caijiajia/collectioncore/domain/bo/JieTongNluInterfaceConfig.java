package cn.caijiajia.collectioncore.domain.bo;

import lombok.Data;

/**
 * 捷通nlu接口配置信息
 * @author liuxiang2640
 * @date 2024/4/30
 */
@Data
public class JieTongNluInterfaceConfig {
    /**
     * 必选，应用标识，由捷通公司提供
     */
    private String appKey;
    /**
     * devKey是应用开发者密钥，由捷通公司提供，用作请求数据签名。
     */
    private String devKey;
    /**
     * 设备标识，一般传入默认值，否则按实际情况设置
     */
    private String udid;
    /**
     * nlu接口地址
     */
    private String url;
    /**
     * 指定QA问答返回结果最大个数。
     * 取值为大于0的正数，默认为1。指定值超过32时，取值32
     */
    private String candnum;
    /**
     * 指定场景问答返回结果最大个数。
     * 取值为大于0的正数，默认为1。指定值超过32时，取值32
     */
    private String scene_candnum;
}
