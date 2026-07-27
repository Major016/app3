package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.response.PhoneTypeRoleResponse;
import cn.fintecher.fplms.service.repository.RoleRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PersonalContactService {

    @Autowired
    private Configs configs;

    @Autowired
    private ConstantConfigService constantConfigService;

    /**
     * 转换号码类型
     *
     * @param originContactRelation 源号码类型
     * @return 转换(翻译)出ares的号码类型
     */
    public String convertContactRelation(String originContactRelation) {
        Map<String, String> phoneTypeConvertMap = configs.getPhoneTypeConvertMap();
        String newContactRelation = phoneTypeConvertMap.get(originContactRelation);
        return StringUtils.isNotBlank(newContactRelation) ? newContactRelation : originContactRelation;
    }

    /**
     * 查询角色拥有的可查看的号码类型,从配置表获取
     */
    public List<PhoneTypeRoleResponse> queryPhoneTypeByRole(Long roleId) {
        List<ConstantConfig> constantConfigList = constantConfigService.findByParentCode("Contact_Relation_Order");
        if (CollectionUtils.isEmpty(constantConfigList)) {
            return new ArrayList<>(0);
        }
        constantConfigList.sort(Comparator.comparing(ConstantConfig::getParamCode));
        // 查询该角色关联的配置
        List<RoleConstantRelation> constantRelationList = constantConfigService.constantRelationByRoleId(roleId);
        return this.genPhoneTypeRoleResponse(constantConfigList, constantRelationList);
    }

    /**
     * 查询多个角色关联的去重后的号码权限常量
     *
     * @return
     */
    public List<PhoneTypeRoleResponse> queryPhoneTypeByRoleList(List<Long> roleIdList) {
        List<ConstantConfig> constantConfigList = constantConfigService.findByParentCode("Contact_Relation_Order");
        if (CollectionUtils.isEmpty(constantConfigList)) {
            return new ArrayList<>(0);
        }
        constantConfigList.sort(Comparator.comparing(ConstantConfig::getParamCode));
        // 查询多个角色关联的常量
        List<RoleConstantRelation> constantRelationList = constantConfigService.constantRelationByRoleIdList(roleIdList);
        return this.genPhoneTypeRoleResponse(constantConfigList, constantRelationList);
    }

    private List<PhoneTypeRoleResponse> genPhoneTypeRoleResponse(List<ConstantConfig> constantConfigList, List<RoleConstantRelation> constantRelationList) {
        Map<String, List<RoleConstantRelation>> constantMap = constantRelationList.stream().collect(Collectors.groupingBy(RoleConstantRelation::getParamCode));
        return constantConfigList.stream().map(constant -> {
            PhoneTypeRoleResponse phoneTypeRoleResponse = new PhoneTypeRoleResponse();
            phoneTypeRoleResponse.setId(constant.getId());
            phoneTypeRoleResponse.setParamCode(constant.getParamCode());
            phoneTypeRoleResponse.setParamName(constant.getParamName());
            phoneTypeRoleResponse.setParamValue(constant.getParamValue());
            List<RoleConstantRelation> hasConstantList = constantMap.get(constant.getParamCode());
            phoneTypeRoleResponse.setAuthFlag(!CollectionUtils.isEmpty(hasConstantList));
            return phoneTypeRoleResponse;
        }).collect(Collectors.toList());
    }

    /**
     * 更新角色可查看的号码类型权限
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePhoneTypeByRole(Long roleId, List<String> paramCodeList, UserModel userModel) {
        List<ConstantConfig> constantConfigList = constantConfigService.findByParentCode("Contact_Relation_Order");
        List<String> allParamCodeList = constantConfigList.stream().map(ConstantConfig::getParamCode).collect(Collectors.toList());
        List<RoleConstantRelation> roleConstantRelationList = constantConfigService.constantRelationByRoleIdAndParamCode(roleId, allParamCodeList);
        // 先逻辑删除,再新增
        if (!CollectionUtils.isEmpty(roleConstantRelationList)) {
            roleConstantRelationList.forEach(relation -> relation.setIsDeleted((byte) 1));
            constantConfigService.updateRelation(roleConstantRelationList);
        }
        if (!CollectionUtils.isEmpty(paramCodeList)) {
            constantConfigService.saveRoleConstantRelation(roleId, paramCodeList, userModel);
        }
    }

}
