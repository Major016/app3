package cn.caijiajia.themis.application.model;

import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseTurnRecord;

import java.util.List;

/**
 * 案件分配更新包装对象
 * 用于批量更新案件信息和转案记录
 *
 * @author Claude Code
 * @date 2026-02-03
 */
public class CaseAllotUpdateWrapper {

    /**
     * 案件ID（用于排序）
     */
    private Long caseId;

    /**
     * 案件更新信息
     */
    private LawCaseInfo updateCaseInfo;

    /**
     * 转案记录列表
     */
    private List<LawCaseTurnRecord> turnRecords;

    /**
     * 构造函数
     *
     * @param caseId 案件ID
     * @param updateCaseInfo 案件更新信息
     * @param turnRecords 转案记录列表
     */
    public CaseAllotUpdateWrapper(Long caseId, LawCaseInfo updateCaseInfo, List<LawCaseTurnRecord> turnRecords) {
        this.caseId = caseId;
        this.updateCaseInfo = updateCaseInfo;
        this.turnRecords = turnRecords;
    }

    /**
     * 获取案件ID
     *
     * @return 案件ID
     */
    public Long getCaseId() {
        return caseId;
    }

    /**
     * 设置案件ID
     *
     * @param caseId 案件ID
     */
    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    /**
     * 获取案件更新信息
     *
     * @return 案件更新信息
     */
    public LawCaseInfo getUpdateCaseInfo() {
        return updateCaseInfo;
    }

    /**
     * 设置案件更新信息
     *
     * @param updateCaseInfo 案件更新信息
     */
    public void setUpdateCaseInfo(LawCaseInfo updateCaseInfo) {
        this.updateCaseInfo = updateCaseInfo;
    }

    /**
     * 获取转案记录列表
     *
     * @return 转案记录列表
     */
    public List<LawCaseTurnRecord> getTurnRecords() {
        return turnRecords;
    }

    /**
     * 设置转案记录列表
     *
     * @param turnRecords 转案记录列表
     */
    public void setTurnRecords(List<LawCaseTurnRecord> turnRecords) {
        this.turnRecords = turnRecords;
    }
}
