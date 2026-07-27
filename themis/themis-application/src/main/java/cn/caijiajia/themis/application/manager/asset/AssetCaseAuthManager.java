package cn.caijiajia.themis.application.manager.asset;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.CaseListType;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * 资处案件权限校验
 */
@Service
@Slf4j
public class AssetCaseAuthManager {
    public static final Map<String , List<String>> ALL_ASSET_CASE_STATUS = new HashMap<>();

    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;

    static {
        // 全部
        List<String> list = Arrays.asList(AssetCaseStatus.INIT.getCode(),
                AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode(),
                AssetCaseStatus.ELIMINATE.getCode(),
                AssetCaseStatus.SOLD.getCode(),
                AssetCaseStatus.SQUARE.getCode(),
                AssetCaseStatus.PACKET.getCode(),
                AssetCaseStatus.WAIT_PACKET.getCode(),
                AssetCaseStatus.PACKET_APPLYING.getCode(),
                AssetCaseStatus.SOLD_APPLYING.getCode()
        );
        // 全部案件池
        ALL_ASSET_CASE_STATUS.put(CaseListType.ALL.name(), list);
        // 待出让案件池
        ALL_ASSET_CASE_STATUS.put(CaseListType.WAIT.name(), Collections.singletonList(AssetCaseStatus.INIT.getCode()));
        // 我的案件池
        ALL_ASSET_CASE_STATUS.put(CaseListType.MY.name(), Collections.singletonList(AssetCaseStatus.SOLD.getCode()));
    }

    /**
     * 案件权限校验
     * @param companyCode companyCode
     * @param caseStatus caseStatus
     * @param caseListType caseListType
     */
    public void checkCaseAuth(String companyCode, String caseStatus, CaseListType caseListType) {
        String name = caseListType.name();
        List<String> allowCaseStatusList = ALL_ASSET_CASE_STATUS.get(name);
        if(CollectionUtils.isEmpty(allowCaseStatusList)){
            throw new CjjClientException(ResponseCode.CASE_AUTH_ERROR.getCode(), ResponseCode.CASE_AUTH_ERROR.getMsg());
        }
        // 数据权限Check
        this.checkCaseAuth(companyCode, caseStatus, allowCaseStatusList);
    }

    /**
     * 案件权限校验
     * @param companyCode companyCode
     * @param caseStatus caseStatus
     * @param allowCaseStatusList allowCaseStatusList
     */
    public void checkCaseAuth(String companyCode, String caseStatus, List<String> allowCaseStatusList) {
        // 数据权限
        this.checkCaseDataAuth(companyCode);
        // 案件状态校验
        if (!allowCaseStatusList.contains(caseStatus)) {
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
