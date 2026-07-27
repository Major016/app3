package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcDepartment;
import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: Duchao
 * @Description: 只针对机构上下级是1：1的场景 或 M:N
 * @Date 10:06 2021/07/25
 */
@Service("departmentService")
@Slf4j
public class DepartmentService {

    @Autowired
    private PlcDepartmentMapper plcDepartmentMapper;

    @Autowired
    private PlcDepartmentExtMapper plcDepartmentExtMapper;


    public List<PlcDepartment> getParentIdBySubDepartmentsV2(Long id) {
        List<PlcDepartment> allDepartments = new ArrayList<>();
        PlcDepartment tempDepartment = plcDepartmentMapper.selectByPrimaryKey(id);
        if (null != tempDepartment) {
            allDepartments.add(tempDepartment);
            List<PlcDepartment> tempSubDepartments = plcDepartmentExtMapper.getDepartCodeBySubDepartments(tempDepartment.getDeptCode());
            for (PlcDepartment d : tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartmentsV2(d.getId()));
            }
        }
        return allDepartments;
    }

}
