package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.ares.domain.PlcUserField;
import cn.caijiajia.aresjob.ares.mapper.PlcUserFieldMapper;
import cn.caijiajia.aresjob.enums.Constants;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class UserFieldRepository {

    @Resource
    private PlcUserFieldMapper userFieldMapper;


    public PlcUserField findModuleByUserId(Long userId){
        Condition<PlcUserField> graphCondition = new Condition<>(PlcUserField.class);
        graphCondition.and().andEqual(PlcUserField::getFieldCode, "module");
        graphCondition.and().andEqual(PlcUserField::getUserId, userId);
        return userFieldMapper.findOne(graphCondition);
    }

    /**
     * 根据UserId、fieldCode查询
     *
     * @param userId    userId
     * @param fieldCode fieldCode
     * @return PlcUserField
     */
    public PlcUserField findByUserIdAndFieldCode(Long userId, String fieldCode) {
        Condition<PlcUserField> condition = new Condition<>(PlcUserField.class);
        condition.and().andEqual(PlcUserField::getFieldCode, fieldCode);
        condition.and().andEqual(PlcUserField::getUserId, userId);
        return userFieldMapper.findOne(condition);
    }

    /**
     * 根据UserId查询
     *
     * @param userId userId
     * @return List<PlcUserField>
     */
    public List<PlcUserField> findByUserId(Long userId) {
        Condition<PlcUserField> condition = new Condition<>(PlcUserField.class);
        condition.and().andEqual(PlcUserField::getUserId, userId);
        return userFieldMapper.findAllByCondition(condition);
    }

    public void insertModule(long userId, String moduleCode){
        PlcUserField plcUserField = new PlcUserField();
        plcUserField.setUserId(userId);
        plcUserField.setFieldValue(moduleCode);
        plcUserField.setFieldCode(Constants.MODULE);
        plcUserField.setOperatorId(Constants.SYSTEM_ID);
        plcUserField.setOperatorRealName(Constants.SYSTEM_STR);
        userFieldMapper.save(plcUserField);
    }

    public void updateModule(Long userId, String moduleCode, Long id) {
        PlcUserField plcUserField = new PlcUserField();
        plcUserField.setId(id);
        plcUserField.setUserId(userId);
        plcUserField.setFieldValue(moduleCode);
        plcUserField.setFieldCode(Constants.MODULE);
        plcUserField.setOperatorId(Constants.SYSTEM_ID);
        plcUserField.setOperatorRealName(Constants.SYSTEM_STR);
        userFieldMapper.updateByPrimaryKey(plcUserField);
    }

    public long checkModuleIfExistByUserId(Long userId){
        Condition<PlcUserField> graphCondition = new Condition<>(PlcUserField.class);
        graphCondition.and().andEqual(PlcUserField::getFieldCode, "module");
        graphCondition.and().andEqual(PlcUserField::getUserId, userId);
        return userFieldMapper.countByCondition(graphCondition);
    }
}

