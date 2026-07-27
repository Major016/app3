package cn.fintecher.fplms.common.enums;

import com.google.common.base.CaseFormat;

/**
 *  @author
 * Created by ChenChang on 2018/6/27.
 */
public interface EnumMessage {
    /**
     * 枚举信息
     * @param e
     * @return
     */
    default String getMessageKey(Enum<?> e) {
        return CaseFormat.LOWER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, e.getClass().getSimpleName()) + '.' + e.name().toLowerCase();
    }
}
