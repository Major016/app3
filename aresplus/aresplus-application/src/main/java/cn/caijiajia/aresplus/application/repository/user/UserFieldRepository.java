package cn.caijiajia.aresplus.application.repository.user;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.domain.bo.PersonManagementTaskConfigBo;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserFieldMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserField;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserFieldExample;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * UserFieldRepository
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/21
 */
@Repository
public class UserFieldRepository {
    @Resource
    private PlcUserFieldMapper plcUserFieldMapper;

    @Resource
    private Configs configs;

    /**
     * 根据用户ID列表查找对应的模块。
     *
     * @param userIds 用户ID的列表，每个ID代表一个用户。
     * @return 返回一个字符串列表，每个字符串代表一个用户对应的模块。
     */
    public List<String> findModuleByUserIds(List<Long> userIds){
        if(CollectionUtils.isEmpty(userIds)){
            return null;
        }
        return plcUserFieldMapper.findModuleByUserIds(userIds);
    }

    /**
     * 根据用户Id、code查询所有数据
     *
     * @param userIdList    userIdList
     * @param fieldCodeList fieldCodeList
     * @return List<PlcUserField>
     */
    public List<PlcUserField> findByUserIdAndFieldCode(List<Long> userIdList, List<String> fieldCodeList) {
        PlcUserFieldExample plcUserFieldExample = new PlcUserFieldExample();
        plcUserFieldExample.createCriteria()
                .andUserIdIn(userIdList)
                .andFieldCodeIn(fieldCodeList);
        return plcUserFieldMapper.selectByExample(plcUserFieldExample);
    }

    /**
     * 根据任务ID和模块名称查找相关用户列表。
     *
     * @param taskId 任务的ID，用于限定用户搜索范围。
     * @param module 模块的名称，用于确定哪些用户与任务相关。
     * @return 返回一个包含相关用户ID的列表。
     */
    public List<Long> findUsersByModule(Long taskId,String module){
        PersonManagementTaskConfigBo personManagementTaskConfigBo = configs.getPersonManagementTaskConfigBo();
        //协催队列code
        List<String> assistModuleCodes = personManagementTaskConfigBo.getAssistModuleCodes();
        //协催人员类型
        List<String> assistPersonTypeCodes = personManagementTaskConfigBo.getAssistPersonTypeCodes();
        if(!CollectionUtils.isEmpty(assistModuleCodes) && assistModuleCodes.contains(module)){
            if(CollectionUtils.isEmpty(assistPersonTypeCodes)){
                return new ArrayList<>();
            }
           return plcUserFieldMapper.findUsersByModuleAssist(taskId,module,assistPersonTypeCodes);
        }else {
           return plcUserFieldMapper.findUsersByModule(taskId,module);
        }
    }

    /**
     * 根据UserId查询
     *
     * @param userId userId
     * @return List<PlcUserField>
     */
    public List<PlcUserField> selectSimpleByUserId(Long userId) {
        return plcUserFieldMapper.selectSimpleByUserId(userId);
    }

}

