package cn.caijiajia.themis.application.manager.law;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.CaseListType;
import cn.caijiajia.themis.domain.enums.LawCaseStatus;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * The type Law case auth manager.
 *
 * @Author dengyuanshuai
 * @Description 案件权限
 * @Date 2023 /9/14
 */
@Service
@Slf4j
public class LawCaseAuthManager {
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    /**
     * 我的案件池，案件状态为“委案中”、“留案审批中“、“已结清”的案件
     */
    public static final List<String> MY_LIST_CASE_STATUS = Arrays.asList(LawCaseStatus.ENTRUSTED.getCode(),
            LawCaseStatus.LEAVE_APPLYING.getCode(),
            LawCaseStatus.SQUARE.getCode());
    /**
     * 待分配案件池，案件状态为“初始化”及“已回收”的所有案件
     */
    public static final List<String> WAIT_LIST_CASE_STATUS = Arrays.asList(LawCaseStatus.INIT.getCode(),
            LawCaseStatus.RECYCLE.getCode());

    /**
     * 案件权限check
     *
     * @param orderNo      订单号
     * @param caseListType 案件池类型
     */
    public void checkCaseAuth(String orderNo, CaseListType caseListType) {
        // 案件
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        // 数据权限
        this.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
    }

    /**
     * 案件权限check
     *
     * @param companyCode  公司Code
     * @param caseStatus   案件状态
     * @param caseListType 案件池类型
     */
    public void checkCaseAuth(String companyCode, String caseStatus, CaseListType caseListType) {
        List<String> allowCaseStatusList;
        switch (caseListType) {
            // 全部案件池
            case ALL:
                // 可看全部状态案件
                allowCaseStatusList = null;
                break;
            // 我的案件池
            case MY:
                allowCaseStatusList = MY_LIST_CASE_STATUS;
                break;
            // 待分配案件池
            case WAIT:
                allowCaseStatusList = WAIT_LIST_CASE_STATUS;
                break;
            default:
                throw new CjjClientException(ResponseCode.CASE_AUTH_ERROR.getCode(), ResponseCode.CASE_AUTH_ERROR.getMsg());
        }
        // 数据权限Check
        this.checkCaseAuth(companyCode, caseStatus, allowCaseStatusList);
    }

    /**
     * 案件权限check
     *
     * @param companyCode         公司Code
     * @param caseStatus          案件状态
     * @param allowCaseStatusList 允许的案件状态
     */
    public void checkCaseAuth(String companyCode, String caseStatus, List<String> allowCaseStatusList) {
        // 数据权限
        this.checkCaseDataAuth(companyCode);
        // 案件状态校验
        if (CollectionUtils.isNotEmpty(allowCaseStatusList) && !allowCaseStatusList.contains(caseStatus)) {
            throw new CjjClientException(ResponseCode.CASE_AUTH_ERROR.getCode(), ResponseCode.CASE_AUTH_ERROR.getMsg());
        }
    }

    /**
     * 案件数据权限check
     *
     * @param companyCode 公司Code
     */
    public void checkCaseDataAuth(String companyCode) {
        // 本人
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            throw new CjjClientException(ResponseCode.CASE_AUTH_ERROR.getCode(), ResponseCode.CASE_AUTH_ERROR.getMsg());
        }
        // 当前机构与子机构
        SysUserBO userBO = UserContext.get();
        List<String> dataAuthCompanyCode = userBO.getDataAuthCompanyCode();
        if (userRoleDataAuthManger.isDataAuthDepartment() && !dataAuthCompanyCode.contains(companyCode)) {
            throw new CjjClientException(ResponseCode.CASE_AUTH_ERROR.getCode(), ResponseCode.CASE_AUTH_ERROR.getMsg());
        }
    }
}