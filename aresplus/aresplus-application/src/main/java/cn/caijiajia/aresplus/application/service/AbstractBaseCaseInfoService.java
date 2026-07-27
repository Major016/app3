package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.domain.vo.caseinfo.BaseCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.CollectionType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.outsource.BaseOutSourceCasePoolRequest;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
/**
 * 这是一个抽象类，用于提供基线案例信息的服务。
 * 它定义了一些基本的服务方法，但不提供具体的实现。
 * 子类可以通过继承这个抽象类，并实现其抽象方法，来提供具体的案例信息服务。
 */
public abstract class AbstractBaseCaseInfoService {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;

    /**
     * 封装 UserModel 中的数据
     * @param userModel UserModel
     * @Param baseCaseInfoQueryVo 基本查询条件
     */
    protected void setUserModelData(UserModel userModel, BaseCaseInfoQueryVo baseCaseInfoQueryVo){
        baseCaseInfoQueryVo.setAdmin(userModel.getIsAdmin() == 1);
        baseCaseInfoQueryVo.setUserId(userModel.getUserId());
        baseCaseInfoQueryVo.setDeptIds(userModel.getDataAuthDeptIds());
        baseCaseInfoQueryVo.setTenantCode(userModel.getSelectTenantCode());
        baseCaseInfoQueryVo.setDeptId(userModel.getDeptId());
    }

    protected void setDataAuthDeptIds(UserModel userModel, BaseCaseInfoQueryVo baseCaseInfoQueryVo) {
        // 催员/主任
        String collectorRealName = baseCaseInfoQueryVo.getCollectorRealName();
        String directorRealName = baseCaseInfoQueryVo.getDirectorRealName();
        // 同时必传校验
        if (StringUtils.isBlank(collectorRealName) && StringUtils.isBlank(directorRealName)) {
            baseCaseInfoQueryVo.setCollectionType(null);
        }
        List<Long> deptIds = userModel.getDataAuthDeptIds();
        List<Long> userIds = userModel.getDeptAllUserId();
        String collectionType = baseCaseInfoQueryVo.getCollectionType();
        CollectionType collectionTypeEnum = INameConvertEnumUtils.convertToEnum(CollectionType.class, collectionType);
        if (collectionTypeEnum == null) {
            if (StringUtils.isNotBlank(collectionType)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "主协催类型不正确，请稍后重试！");
            }
            baseCaseInfoQueryVo.setDeptIds(deptIds);
            baseCaseInfoQueryVo.setUserIds(userIds);
            return;
        }
        switch (collectionTypeEnum) {
            case MAJOR:
            case ASSIST:
                if (StringUtils.isNotBlank(directorRealName)) {
                    List<Long> directorUserOwnDeptIdList = plcDepartmentMapper.selectDeptIdByRealNameLike("%" + directorRealName + "%");
                    List<Long> directorUserAdminDeptIdList = plcUserMapper.selectAdminDeptIdByRealNameLike("%" + directorRealName + "%");
                    directorUserOwnDeptIdList.addAll(directorUserAdminDeptIdList);
                    if (CollectionUtils.isEmpty(directorUserOwnDeptIdList)) {
                        return;
                    }
                    deptIds.retainAll(directorUserOwnDeptIdList);
                }
                if (StringUtils.isNotBlank(collectorRealName)) {
                    List<Long> collectorUserIdList = plcUserMapper.selectUserIdByRealName("%" + collectorRealName + "%");
                    if (CollectionUtils.isEmpty(collectorUserIdList)) {
                        return;
                    }
                    userIds.retainAll(collectorUserIdList);
                }
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "主协催类型不正确，请稍后重试！");
        }
        baseCaseInfoQueryVo.setDeptIds(deptIds);
        baseCaseInfoQueryVo.setUserIds(userIds);
    }

    /**
     * 设置主催、主任查询条件
     *
     * @param baseCaseInfoQueryVo queryVo
     * @return boolean true 是 false 否
     */
    protected boolean setCollectionTypeSearch(BaseCaseInfoQueryVo baseCaseInfoQueryVo) {
        // 催员/主任
        String collectorRealName = baseCaseInfoQueryVo.getCollectorRealName();
        String directorRealName = baseCaseInfoQueryVo.getDirectorRealName();
        // 同时必传校验
        if (StringUtils.isBlank(collectorRealName) && StringUtils.isBlank(directorRealName)) {
            baseCaseInfoQueryVo.setCollectionType(null);
        }
        // CollectionType 枚举校验
        String collectionType = baseCaseInfoQueryVo.getCollectionType();
        CollectionType collectionTypeEnum = INameConvertEnumUtils.convertToEnum(CollectionType.class, collectionType);
        if (collectionTypeEnum == null) {
            if (StringUtils.isNotBlank(collectionType)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "主协催类型不正确，请稍后重试！");
            }
            // 未传值场景
            return true;
        }
        // 主任、主催
        List<Long> deptIds = null;
        List<Long> userIds = null;
        switch (collectionTypeEnum) {
            case MAJOR:
            case ASSIST:
                // 主催所在机构负责人查询
                if (StringUtils.isNotBlank(directorRealName)) {
                    // 机构负责人模糊查询
                    List<Long> directorUserOwnDeptIdList = plcDepartmentMapper.selectDeptIdByRealNameLike("%" + directorRealName + "%");
                    // 是否是管理员模糊查询
                    List<Long> directorUserAdminDeptIdList = plcUserMapper.selectAdminDeptIdByRealNameLike("%" + directorRealName + "%");
                    // 合并数据
                    directorUserOwnDeptIdList.addAll(directorUserAdminDeptIdList);
                    if (CollectionUtils.isEmpty(directorUserOwnDeptIdList)) {
                        // 查询主任未命中
                        return false;
                    }
                    deptIds = directorUserOwnDeptIdList;
                }
                // 主催查询
                if (StringUtils.isNotBlank(collectorRealName)) {
                    // 主催模糊查询
                    List<Long> collectorUserIdList = plcUserMapper.selectUserIdByRealName("%" + collectorRealName + "%");
                    if (CollectionUtils.isEmpty(collectorUserIdList)) {
                        // 查询主催未命中
                        return false;
                    }
                    userIds = collectorUserIdList;
                }
                break;
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "主协催类型不正确，请稍后重试！");
        }
        // 主任 ｜ 主催 查询命中
        baseCaseInfoQueryVo.setDeptIds(deptIds);
        baseCaseInfoQueryVo.setUserIds(userIds);
        return true;
    }

    protected void getSortParam(BaseOutSourceCasePoolRequest caseBaseSearchRequest, OutsourceQueryVo outsourceQueryVo) {
        /**
         * 排序条件的处理
         */
        if(!CollectionUtils.isEmpty(caseBaseSearchRequest.getSorts())){
            List<String> sorts = caseBaseSearchRequest.getSorts();
            ArrayList<String> sortList = new ArrayList<>();

            for (String item: sorts) {
                item = item.replace(",", " ");
                item = item.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
                sortList.add(item);
            }

            outsourceQueryVo.setSorts(sortList);
        }
    }
}
