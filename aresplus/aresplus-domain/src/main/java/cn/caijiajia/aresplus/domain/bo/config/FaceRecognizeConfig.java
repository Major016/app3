package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

/**
 * 人脸识别配置
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeConfig {
    /**
     * 人脸识别结果获取重试次数
     */
    private Integer resultRetryTime;
    /**
     * 补偿近X分钟的人脸识别记录
     */
    private Integer compensateMinute;
    /**
     * 人脸授权协议Code
     */
    private String faceAgreementCode;
    /**
     * 协议场景
     */
    private String sceneType;
    /**
     * 协议生成阶段
     */
    private String scenePeriod;

    /**
     * defaultConfig
     *
     * @return FaceFecognizeConfig
     */
    public static FaceRecognizeConfig defaultConfig() {
        FaceRecognizeConfig config = new FaceRecognizeConfig();
        config.setResultRetryTime(2);
        config.setCompensateMinute(30);
        config.setFaceAgreementCode("ares_face_tenxun");
        config.setSceneType("COLLECT_STEP");
        config.setScenePeriod("FACE_MATCH_LOGIN");
        return config;
    }
}
