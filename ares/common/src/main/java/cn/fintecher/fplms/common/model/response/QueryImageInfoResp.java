package cn.fintecher.fplms.common.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryImageInfoResp implements Serializable {

    // 序列化
    private static final long serialVersionUID = 101L;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 影像ID
     */
    private String imgId;

    /**
     * 采集场景
     */
    private String sceneCode;

    /**
     * 采集场景中文名称
     */
    private String sceneName;

    /**
     * 影像类型
     */
    private String imgType;

    /**
     * 影像类型名称
     */
    private String imgTypeName;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 业务序列号
     */
    private String bizSerial;

    /**
     * 存储介质
     */
    private String storageMedia;

    /**
     * 供应商
     */
    private String supplier;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 对客采集时间
     */
    private Date collectAt;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 文件格式
     */
    private String fileFormat;

    /**
     * 文件大小(单位: 比特 Bit）
     */
    private Long fileSize;

    /**
     * 文件状态
     */
    private String status;

    /**
     * 是否加密
     */
    private String encryptFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 更新时间
     */
    private String imgBase64;

}
