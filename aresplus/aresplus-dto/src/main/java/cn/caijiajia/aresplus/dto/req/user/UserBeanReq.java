package cn.caijiajia.aresplus.dto.req.user;

import cn.caijiajia.aresplus.dto.enums.CallAssistType;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author 用户查询请求（字段校验需自己保证）
 * @date 2024/08/07
 * @description
 */
@Data
public class UserBeanReq implements Serializable {
    private static final long serialVersionUID = -5646605305502482218L;
    /**
     * 用户id数组
     */
    private List<Long> userIdList;
    /**
     * 机构id
     */
    private Long deptId;
    /**
     * 人员类型code,从常量表中取得
     */
    private String userTypeCode;
    /**
     * 模块code,从常量表中取得
     */
    private String moduleCode;
    /**
     * 分案开关,枚举值OPEN、CLOSE
     */
    private CaseSwitchTypeEnum caseSwitch;
    /**
     * 分案系数
     */
    private BigDecimal proportion;
    /**
     * 是否为管理员
     */
    private Integer isAdmin;
    /**
     * 用户状态
     */
    private String userStatus;
    /**
     * 辅助类型
     */
    private CallAssistType callAssistType;
    /**
     * 作业标签
     */
    private String jobLabel;

}
