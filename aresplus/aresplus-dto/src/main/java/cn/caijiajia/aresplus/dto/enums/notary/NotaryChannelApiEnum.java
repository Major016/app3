package cn.caijiajia.aresplus.dto.enums.notary;

import lombok.Getter;

/**
 * @author admin
 */
@Getter
public enum NotaryChannelApiEnum {
    /**
     * 获取文件上传地址
     */
    SUYUAN_FILE_URL("suyuanFileUrl", "获取文件上传地址"),

    /**
     * 文件上传
     */
    SUYUAN_FILE_UPLOAD("suyuanUploadUrl", "文件上传"),

    /**
     * 公证业务签署状态查询
     */
    SUYUAN_SIGN_STATUS_QUERY("suyuanSignStatusQuery", "公证业务签署状态查询"),


    /**
     * 赋强公证业务撤销
     */
    NOTARY_SERVICE_CANCEL("suyuanServiceCancel", "赋强公证业务撤销"),


    /**
     * 速猿公证申请
     */
    NOTARY_CREATE("suyuanNotaryCreate", "公证申请"),


    /**
     * 公证办理短信
     */
    NOTARY_SMS("suyuanNotarySms", "公证办理短信"),

    /**
     * 申请执行证书
     */
    NOTARY_EXECUTE("suyuanNotaryExecute", "申请执行证书"),


    /**
     * 提交意愿视频
     */
    NOTARY_FACE_CONFIRM("suyuanFaceConfirmReq", "提交意愿视频确认"),

    /**
     * 补充执⾏证书材料
     */
    NOTARY_MATERIAL_APPEND("suYuanMaterialAppend", "补充执⾏证书材料")
    ;



    private final String field;
    private final String desc;

    NotaryChannelApiEnum(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }

    public static NotaryChannelApiEnum getEnum(String field) {
        for (NotaryChannelApiEnum apiEnum : values()) {
            if (apiEnum.getField().equals(field)) {
                return apiEnum;
            }
        }
        return null;
    }

}
