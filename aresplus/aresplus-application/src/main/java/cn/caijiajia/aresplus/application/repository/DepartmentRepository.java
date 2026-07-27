package cn.caijiajia.aresplus.application.repository;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.hutool.core.collection.CollectionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DepartmentRepository
 */
@Repository
public class DepartmentRepository {
    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    /**
     * 获取所有部门的信息列表。
     *
     * @return 返回一个包含所有部门信息的List对象。
     */
    public List<Department> getAllDepartments() {
        Condition<Department> graphCondition = new Condition<>(Department.class);
        graphCondition.and().andEqual(Department::getDeptStatus, "ENABLED");
        return plcDepartmentMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("id", Direction.ASC));
    }

    /**
     * 查询所有根部门
     *
     * @param rootId 根部门的ID，如果需要查询所有根部门，可以传入null或特定的根部门ID
     * @return 返回根部门的列表，如果没有找到根部门则返回空列表
     */
    public String queryAllRootDepartments(Long rootId){
        List<Department> departmentArrayList = new ArrayList<>();
        Department department = queryDepartmentById(rootId);
        departmentArrayList.add(department);

        if(rootId != null){
            queryRootDepartment(rootId, departmentArrayList);
        }

        String rootString = departmentArrayList.stream().map(Department::getDeptName)
                .collect(Collectors.joining("/"));
        return rootString;
    }
    /**
     * 查询根部门及其子部门信息。
     *
     * @param id 根部门的ID，用于查询根部门及其子部门的信息。
     * @param departmentList 用于存储查询结果的部门列表。
     */
    public void queryRootDepartment(Long id, List<Department> departmentList){

        Condition<Department> graphCondition = new Condition<>(Department.class);
        graphCondition.and().andEqual(Department::getDeptStatus, "ENABLED");
        graphCondition.and().andEqual(Department::getId, id);

        Department department = plcDepartmentMapper.findOne(graphCondition);

        if(department != null){
            departmentList.add(0, department);
            Long parentId = department.getParentId();
            queryRootDepartment(parentId, departmentList);
        }
    }

    /**
     * 根据部门ID查询部门信息。
     *
     * @param id 部门的唯一标识符。
     * @return 返回查询到的部门对象，如果找不到对应部门，则返回null。
     */
    public Department queryDepartmentById(Long id){
        Condition<Department> graphCondition = new Condition<>(Department.class);
        graphCondition.and().andEqual(Department::getDeptStatus, "ENABLED");
        graphCondition.and().andEqual(Department::getId, id);

        Department department = plcDepartmentMapper.findOne(graphCondition);
        return department;
    }

    /**
     * 根据部门ID列表查询部门名称。
     * @param ids ids
     * @return Map<Long, String>
     */
    public Map<Long, String> queryNamesByIds(List<Long> ids){

        List<Department> list = plcDepartmentMapper.findByIdList(ids);
        if(CollectionUtil.isEmpty(list)){
            return new HashMap<>();
        }
        return list.stream().collect(Collectors.toMap(Department::getId, Department::getDeptName));
    }

    /**
     * 根据部门名称模糊查询部门信息。
     * @param name name
     * @return List<Department>
     */
    public List<Department> queryDepartmentLikeName(String name){
        Condition<Department> graphCondition = new Condition<>(Department.class);
        if(StringUtils.isEmpty(name)){
            graphCondition.and().andEqual(Department::getDeptStatus, "ENABLED");
        } else {
            graphCondition.and().andEqual(Department::getDeptStatus, "ENABLED");
            graphCondition.and().andLike(Department::getDeptName, "%" + name + "%");
        }
        return plcDepartmentMapper.findAllByConditionHints(graphCondition, new Hints<>().addSort("id", Direction.ASC).limit(20));
    }
}
