package cn.caijiajia.aresplus.domain.bo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * QualityResultInfoMsg
 *
 * @author shijianpeng
 */
@Data
public class QualityResultInfoMsg implements Serializable {
    private static final long serialVersionUID = -1105503271104849534L;
    /**
     * 本次人工质检完的我方(collectioncore)自建的质检结果流水号(quality_result_info表主键)
     */
    private Long qualityResultInfoId;
    /**
     * 一条录音或文本唯一标识流水号
     */
    private String sourceId;
    /**
     * 质检元数据类型 AUDIO：录音 TEXT：文本
     */
    private String qualityDataType;
    /**
     * 质检元数据（录音或者文本）来源 workPhone:工作手机 or SMS：短信 or WECHAT:微信
     */
    private String qualityDataSource;
    /**
     * 质检源KEY
     */
    private String qualitySourceKey;
    /**
     * 质检结果 1:质检合格 0：质检不合格
     */
    private Integer qualified;
    /**
     * 具体的质检分数
     */
    private Integer score;
    /**
     * 坐席id
     */
    private String staffId;
    /**
     * 坐席姓名
     */
    private String staffName;
    /**
     * 推送质检流水号对应的uid
     */
    private String uid;
    /**
     * 命中的画像标签
     */
    private List<EntitiesDTO> entities;
    /**
     * 命中的流程质检
     */
    private List<ComplexEntitiesDTO> complexEntities;
    /**
     * 质检员id
     */
    private String verifiedStaffId;
    /**
     * 会话类型
     */
    private String sessionType;

    /**
     * EntitiesDTO
     */
    @Data
    public static class EntitiesDTO {
        /**
         * 标签画像表hit_feature_record主键
         */
        private Long id;
        /**
         * evidence 标签类型
         */
        private String evidenceType;
        /**
         * evidence 标签证据
         */
        private String evidence;
        /**
         * name 标签名称
         */
        private String name;
        /**
         * score 分数
         */
        private Integer score;
        /**
         * startTime 证据的时间
         */
        private String startTime;
    }

    /**
     * ComplexEntitiesDTO
     */
    @Data
    public static class ComplexEntitiesDTO {
        /**
         * 流程质检项在流程质检记录表上的id
         * hit_process_quality_item_record 主键
         */
        private Long id;
        /**
         * name 流程质检项名称
         */
        private String name;
        /**
         * qualified 质检结果
         */
        private Boolean qualified;
        /**
         * score 分数
         */
        private Integer score;
    }

}