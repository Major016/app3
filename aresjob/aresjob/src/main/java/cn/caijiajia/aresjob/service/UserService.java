package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcHandleMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcUserMapper;
import cn.caijiajia.aresjob.enums.ProfessionalStatus;
import cn.caijiajia.aresjob.job.impl.TenantCaseDistributeService;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:18
 * @Description:
 */
@Log4j2
@Service("userService")
public class UserService {


    @Autowired
    private DepartmentService departmentService;


    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private PlcUserMapper plcUserMapper;

    @Autowired
    private PlcHandleMapper plcHandleMapper;
    @Autowired
    private TenantCaseDistributeService tenantCaseDistributeService;

    /*public List<PlcUser> findUsersByDeptCode(String deptCode) {
        PlcDepartmentExample departmentExample = new PlcDepartmentExample();
        departmentExample.createCriteria().andDeptCodeEqualTo(deptCode);
        List<PlcDepartment> departments = plcDepartmentMapper.selectByExample(departmentExample);
        PlcDepartment plcDepartment = CollectionUtils.isEmpty(departments) ? null : departments.get(0);
        if (plcDepartment != null) {
            List<PlcDepartment> parentIdBySubDepartments = departmentService.getParentIdBySubDepartmentsV2(plcDepartment.getId());
            if (CollectionUtils.isNotEmpty(parentIdBySubDepartments)) {
                List<Long> collect = parentIdBySubDepartments.stream().map(PlcDepartment::getId).collect(Collectors.toList());
                PlcUserExample plcUserExample = new PlcUserExample();
                plcUserExample.createCriteria().andDeptIdIn(collect).andIsDelEqualTo(1);
                return plcUserMapper.selectByExample(plcUserExample);
            }
        }
        return null;
    }*/

    public List<PlcUser> findUsersByDeptCodeV2(String deptCode) {
        PlcDepartmentExample departmentExample = new PlcDepartmentExample();
        departmentExample.createCriteria().andDeptCodeEqualTo(deptCode);
        List<PlcDepartment> departments = plcDepartmentMapper.selectByExample(departmentExample);
        PlcDepartment plcDepartment = CollectionUtils.isEmpty(departments) ? null : departments.get(0);
        if (plcDepartment != null) {
            List<PlcDepartment> parentIdBySubDepartments = departmentService.getParentIdBySubDepartmentsV2(plcDepartment.getId());
            if (CollectionUtils.isNotEmpty(parentIdBySubDepartments)) {
                List<Long> collect = parentIdBySubDepartments.stream().map(PlcDepartment::getId).collect(Collectors.toList());
                PlcUserExample plcUserExample = new PlcUserExample();
                plcUserExample.createCriteria().andDeptIdIn(collect).andIsDelEqualTo(1);
                return plcUserMapper.selectByExample(plcUserExample);
            }
        }
        return Collections.emptyList();

    }

    public List<PlcUser> userList(List<Long> userIds) {
        PlcUserExample plcUserExample = new PlcUserExample();
        plcUserExample.createCriteria().andIdIn(userIds).andUserStatusEqualTo(ProfessionalStatus.ONTHEJOB.name());
        return plcUserMapper.selectByExample(plcUserExample);
    }



    List<PlcUser> getDistributeUserList(PlcRuleCode plcRuleCode){
        String ruleCode = plcRuleCode.getRuleCode();
        //规则码下经办
        List<Long> userIdList = plcHandleMapper.findUserIdByRule(ruleCode);
        if (CollectionUtils.isEmpty(userIdList)) {
            log.info("规则码下经办为空, ruleCode:{}", ruleCode);
            return null;
        }
        //经办是否在职
        List<PlcUser> userList = plcUserMapper.findByIdList(userIdList);
        if (CollectionUtils.isEmpty(userList)) {
            log.info("规则码下经办为空, ruleCode:{}", ruleCode);
            return null;
        }
        //经办系数是否为0
        userList = userList.stream().filter(user -> user.getProportion().compareTo(new BigDecimal(0)) > 0).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(userList)) {
            //未运行的规则码
            log.info("规则码催收资源分案系数都为0, ruleCode:{}", ruleCode);
            return null;
        }
        //经办开关是否打开
        userList = tenantCaseDistributeService.collectionFiltration(userList.stream().map(PlcUser::getId).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(userList)) {
            //未运行的规则码
            log.info("该规则码下{}:催收资源未参与分案!", plcRuleCode.getRuleCode());
            return null;
        }
        return userList;
    }


}
