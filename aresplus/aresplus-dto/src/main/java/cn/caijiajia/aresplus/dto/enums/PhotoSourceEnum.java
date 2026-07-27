package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Objects;

/**
  * 图片来源枚举
 */
public enum PhotoSourceEnum {
    PLC_USER_SUPPLEMENT("plc_user_supplement","用户影像资料库"),
    PLC_COLLECTION_FILE_INFO("plc_collection_file_info", "本地资料表"),
    WORK_ORDER_CERTIFICATE("work_order_certificate", "工单凭证"),

    WORK_ORDER_FILE("work_order_file", "工单附件"),
    ;
    private String type;
    private String desc;

    PhotoSourceEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }

    public static PhotoSourceEnum findByType(String type) {
        for (PhotoSourceEnum e : PhotoSourceEnum.values()) {
            if (Objects.equals(e.getType(), type)) {
                return e;
            }
        }
        throw new CjjClientException(500, "错误的算法资源配置类型");
    }
}
