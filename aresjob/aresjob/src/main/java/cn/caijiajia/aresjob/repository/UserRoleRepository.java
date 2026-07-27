package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcUserRole;
import cn.caijiajia.aresjob.ares.mapper.PlcUserRoleMapper;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class UserRoleRepository {

    @Resource
    private PlcUserRoleMapper plcUserRoleMapper;

    public void deleteRolesByUserId(Long userId, List<Long> roleList){
        /**
         * 删除角色
         */
        Condition<PlcUserRole> graphCondition = new Condition<>(PlcUserRole.class);
        graphCondition.and().andEqual(PlcUserRole::getUserId, userId);
        graphCondition.and().andIn(PlcUserRole::getRoleId, roleList);
        plcUserRoleMapper.delete(graphCondition);
    }

    public void addRolesByUserId(Long userId, List<Long> roleList){
        Condition<PlcUserRole> queryCondition = new Condition<>(PlcUserRole.class);
        queryCondition.and().andEqual(PlcUserRole::getUserId, userId);

        List<PlcUserRole> userRoles = plcUserRoleMapper.findAllByCondition(queryCondition);
        List<Long> originalRoles = userRoles.stream().map(PlcUserRole::getRoleId).collect(Collectors.toList());

        Set<Long> addRoles = new HashSet<>(roleList);

        for (Long originalRole : originalRoles) {
            addRoles.remove(originalRole);
        }

        if(!CollectionUtils.isEmpty(addRoles)){

            List<PlcUserRole> plcUserRoles = addRoles.stream().map(item -> {
                PlcUserRole plcUserRole = new PlcUserRole();
                plcUserRole.setUserId(userId);
                plcUserRole.setRoleId(item);

                return plcUserRole;
            }).collect(Collectors.toList());

            plcUserRoleMapper.saveAll(plcUserRoles);
        }
    }

    public void coverRoles(Long userId, List<Long> roleList){
        if(CollectionUtils.isEmpty(roleList)){
            throw new CjjClientException(ErrorResponseConstant.PERSON_EXEC_ROLE_ADD_NULL_CODE,
                    ErrorResponseConstant.PERSON_EXEC_ROLE_ADD_NULL_MSG);
        }

        Condition<PlcUserRole> graphCondition = new Condition<>(PlcUserRole.class);
        graphCondition.and().andEqual(PlcUserRole::getUserId, userId);

        plcUserRoleMapper.delete(graphCondition);

        List<PlcUserRole> plcUserRoles = roleList.stream().map(item -> {
            PlcUserRole plcUserRole = new PlcUserRole();
            plcUserRole.setUserId(userId);
            plcUserRole.setRoleId(item);

            return plcUserRole;
        }).collect(Collectors.toList());

        plcUserRoleMapper.saveAll(plcUserRoles);
    }

    public List<Long> findRoleByUserId(Long userId){
        Condition<PlcUserRole> queryCondition = new Condition<>(PlcUserRole.class);
        queryCondition.and().andEqual(PlcUserRole::getUserId, userId);

        List<PlcUserRole> userRoles = plcUserRoleMapper.findAllByCondition(queryCondition);
        List<Long> originalRoles = userRoles.stream().map(PlcUserRole::getRoleId).collect(Collectors.toList());
        return originalRoles;
    }

    public void deleteRoleByUserId(Long userId){
        Condition<PlcUserRole> graphCondition = new Condition<>(PlcUserRole.class);
        graphCondition.and().andEqual(PlcUserRole::getUserId, userId);

        plcUserRoleMapper.delete(graphCondition);
    }


}
