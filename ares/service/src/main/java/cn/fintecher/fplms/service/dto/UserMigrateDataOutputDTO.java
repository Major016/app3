package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.service.service.user.AbstractUserMigrateDataHandler;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户迁移数据输出
 *
 * @author shijianpeng
 */
@Data
public class UserMigrateDataOutputDTO implements Serializable {
    private static final long serialVersionUID = 8112662136086680329L;
    /**
     * 错误码
     */
    private List<AbstractUserMigrateDataHandler.MigrateDataErrorCode> errorCodeList;
}
