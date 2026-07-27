package cn.caijiajia.aresjob.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * InnerssoConfigDTO
 *
 * @author shijianpeng
 */
@Data
public class InnerssoConfigDTO implements Serializable {
    private static final long serialVersionUID = 7510781841444649200L;
    /**
     * 需要同步的部门Id
     */
    private String syncInnerssoDeptId;
    /**
     * 入职人员所在机构
     */
    private Long entryDeptId;
    /**
     * 离职人员所在机构
     */
    private Long departureDeptId;
    /**
     * 发送入离职消息通知的角色Id
     */
    private List<Long> msgNoticeRoleIds;
    /**
     * 类型
     */
    private String businessType;
}



