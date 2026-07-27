package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.RuleCategory;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * @author 项目名称：fplms-server
 * 类 名 称：CaseInfoRecord
 * 创建时间：2020/2/24 18:40
 * 创 建 人：cowwa
 * 类 描 述：
 */
@Data
public class CaseInfoRecordJdbc implements Serializable {
    private static final long serialVersionUID = -1L;
    private Long id;

    private String caseNumber;

    private Long currentCollectorId;

    private String currentCollectorRealName;

    private String currentCollectorCode;

    private Long deptId;

    private String deptCode;

    private String deptName;

    private Date caseExpireDate;

    private Date assistCaseExpireDate;

    private Long assistCollectorId;

    private String assistCollectorRealName;

    private Long assistDeptId;

    private String assistDeptCode;

    private Date distributeTime;

    private String ruleCode;

    private RuleCategory ruleCategory;

    private Date createdAt;

    private Date updatedAt;

    private String operatorRealName;

    private Long operatorId;

    private String assistDeptName;

    private String tenantCode;


}
