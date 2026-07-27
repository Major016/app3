package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.service.service.user.AbstractUserMigrateDataHandler;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户迁移数据输入
 *
 * @author shijianpeng
 */
@Data
public class UserMigrateDataInputDTO implements Serializable {
    private static final long serialVersionUID = 8211875507738614536L;
    /**
     * 源头用户名
     */
    private String sourceUserName;
    /**
     * 目标用户名
     */
    private String targetUserName;
    /**
     * 迁移数据类型
     */
    private List<AbstractUserMigrateDataHandler.MigrateDataType> migrateDataTypeList;
}
