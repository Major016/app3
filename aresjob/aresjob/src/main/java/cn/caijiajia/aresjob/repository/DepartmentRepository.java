package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcDepartment;
import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class DepartmentRepository {
    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    public List<PlcDepartment> getDepartCodeBySubDepartments(String parentCode){
        List<PlcDepartment> subDepartments = plcDepartmentMapper.getDepartCodeBySubDepartments(parentCode);
        return subDepartments;
    }

    public List<Long> getIdBySubDepartments(Long id) {
        List<Long> longList = plcDepartmentMapper.getIdBySubDepartments(id);
        return  longList;
    }

    public List<PlcDepartment> getAllDepartments() {
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getDeptStatus, "ENABLED");
        List<PlcDepartment> departments = plcDepartmentMapper.findAllByCondition(graphCondition);
        return departments;
    }

    /**
     * 递归查询父级组织结构，并以 A/B/C 的形式返回
     * @param rootId
     * @return
     */
    public String queryAllRootDepartments(Long rootId){
        List<PlcDepartment> departmentArrayList = new ArrayList<>();
        PlcDepartment department = this.queryEnableDepartmentById(rootId);
        departmentArrayList.add(department);

        if(rootId != null){
            queryRootDepartment(rootId, departmentArrayList);
        }

        String rootString = departmentArrayList.stream().map(PlcDepartment::getDeptName)
                .collect(Collectors.joining("/"));
        return rootString;
    }

    /**
     * 递归查询父级的组织结构
     * @param id
     * @param departmentList
     */
    public void queryRootDepartment(Long id, List<PlcDepartment> departmentList){

        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getDeptStatus, "ENABLED");
        graphCondition.and().andEqual(PlcDepartment::getId, id);

        PlcDepartment department = plcDepartmentMapper.findOne(graphCondition);

        if(department != null){
            departmentList.add(0, department);
            Long parentId = department.getParentId();
            queryRootDepartment(parentId, departmentList);
        }
    }

    /**
     * 查询启用的机构
     *
     * @param id id
     * @return PlcDepartment
     */
    public PlcDepartment queryEnableDepartmentById(Long id) {
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getDeptStatus, "ENABLED");
        graphCondition.and().andEqual(PlcDepartment::getId, id);
        return plcDepartmentMapper.findOne(graphCondition);
    }

    /**
     * 查询机构
     *
     * @param id id
     * @return PlcDepartment
     */
    public boolean existsDepartmentById(Long id) {
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getId, id);
        return plcDepartmentMapper.countByCondition(graphCondition) > 0;
    }

    public PlcDepartment getDepartmentByName(String deptName){
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getDeptName, deptName);
        PlcDepartment department = plcDepartmentMapper.findOne(graphCondition);
        return department;
    }

    /**
     * 查询用户为负责人的组织机构
     * @param userName
     * @return
     */
    public List<PlcDepartment> checkIfDepartmentOwner(String userName) {
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andEqual(PlcDepartment::getDeptOwnerUserName, userName);

        List<PlcDepartment> departmentList = plcDepartmentMapper.findAllByCondition(graphCondition);
        return departmentList;
    }

    public void updateByDepartmentIds(PlcDepartment department, List<Long> deptIds) {
        Condition<PlcDepartment> graphCondition = new Condition<>(PlcDepartment.class);
        graphCondition.and().andIn(PlcDepartment::getId, deptIds);

        plcDepartmentMapper.update(department, graphCondition);
    }
}

