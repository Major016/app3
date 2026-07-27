package cn.caijiajia.collection.bo.colcrm;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import cn.caijiajia.collection.common.serialzer.NewMobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;
import org.apache.commons.lang3.EnumUtils;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserMobileChangeLogVo {
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String oldMobile;
    @JSONField(serializeUsing = NewMobileLastSerializer.class)
    private String newMobile;
    private Date applyTime;
    private String changeAt; // 生效时间
    private String applyStatus; // 变更状态
    private String failReason; // 变更失败原因

    @AllArgsConstructor
    @Getter
    public static enum ApplyStatusEnum {
        CREATED("CREATED", "创建"),
        AUDITING("AUDITING", "审核中"),
        ACCEPTED("ACCEPTED", "审核通过"),
        DENIED("DENIED", "审核拒绝");

        private String value;
        private String label;
    }

    public static String getLabelFromValue(String type) {
        ApplyStatusEnum enums = EnumUtils.getEnum(ApplyStatusEnum.class, type);
        return enums == null ? null : enums.getLabel();
    }
}
