package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.User;
import lombok.Data;

import java.io.Serializable;

/**
 * 离职递补用户数据迁移公用数据
 *
 * @author shijianpeng
 */
@Data
public class UserMigratePublicDataDTO implements Serializable {
    private static final long serialVersionUID = 1151593791049704335L;
    /**
     * 源头用户
     */
    private User sourceUser;
    /**
     * 目标用户
     */
    private User targetUser;
    /**
     * 当前操作用户
     */
    private UserModel userModel;
}
