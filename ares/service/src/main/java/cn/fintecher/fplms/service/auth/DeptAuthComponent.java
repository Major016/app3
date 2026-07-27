package cn.fintecher.fplms.service.auth;

import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.QDepartment;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.hutool.core.util.ArrayUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The type Dept auth component.
 */
@Slf4j
@Component
public class DeptAuthComponent {

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private AuthRedisComponent authRedisComponent;

    @Value("${ares.top.dept}")
    private String topDept;

    private static final String TOP_DEPT_DEF = "0000";

    /**
     * Del dept redis.
     *
     * @param deptId the dept id
     */
    public void delDeptRedis(Long deptId) {
        // 删除当前部门key
        String key = CollectionRedisKey.Auth.CACHE_DEPT_PREFIX + deptId;
        authRedisComponent.deleteKey(key);
    }

    /**
     * Init all dept auth.
     */
    public void initAllDeptAuth() {
        // 增加对全部案件的分案处理
        List<Department> all = departmentRepository.findAll();

        if (!all.isEmpty()) {
            initAllDeptAuth(all);
        }

        log.info("初始化部门权限完成:{}条", all.size());
    }

    /**
     * Init all dept auth.
     *
     * @param all the all
     */
    public void initAllDeptAuth(List<Department> all) {
        Map<Long, Department> allDeptMap = new HashMap<>(all.size());
        all.forEach(department -> allDeptMap.put(department.getId(), department));

        all.forEach(department -> {
            Long key = department.getId();
            String msg = findDeptMsg(department, allDeptMap);

            // 保存数据进redis
            String redisKey = CollectionRedisKey.Auth.CACHE_DEPT_PREFIX + key;
            authRedisComponent.setDataToRedis(redisKey, msg);
        });

    }

    /**
     * 根据部门id
     *
     * @param deptId 部门id
     * @return string
     */
    public String findDeptMsgById(Long deptId) {
        String key = CollectionRedisKey.Auth.CACHE_DEPT_PREFIX + deptId;
        String value = authRedisComponent.getValue(key);
        if (!StringUtils.isEmpty(value)) {
            return value;
        }

        Optional<Department> one = departmentRepository.findOne(QDepartment.department.id.eq(deptId));
        if (one.isPresent()) {
            return findDeptMsg(one.get());
        }

        return topDeptMsg();
    }


    /**
     * 查询部门及以上组织架构树
     *
     * @param dept the dept
     * @return string
     */
    public String findDeptMsg(Department dept) {
        String deptMsg = findDeptMsgByRedis(dept);
        if (!StringUtils.isEmpty(deptMsg)) {
            return deptMsg;
        }

        // 从db中检索数据
        return findDeptMsgByDb(dept);
    }

    /**
     * Find dept msg string.
     *
     * @param dept       the dept
     * @param allDeptMap the all dept map
     * @return the string
     */
    public String findDeptMsg(Department dept, Map<Long, Department> allDeptMap) {
        String deptMsg = findDeptMsgByRedis(dept);
        if (!StringUtils.isEmpty(deptMsg)) {
            return deptMsg;
        }

        // 从db中检索数据
        return createDeptMsg(allDeptMap.get(dept.getId()), allDeptMap);
    }

    /**
     * Find dept msg by redis string.
     *
     * @param dept the dept
     * @return the string
     */
    public String findDeptMsgByRedis(Department dept) {
        if (null != dept.getParent() && null != dept.getParent().getId()) {
            String parentRedisKey = CollectionRedisKey.Auth.CACHE_DEPT_PREFIX + dept.getParent().getId();
            String value = authRedisComponent.getValue(parentRedisKey);
            if (!StringUtils.isEmpty(value)) {
                return value + "-" + dept.getId();
            }
        } else {
            return dept.getId() + "";
        }

        return null;
    }

    /**
     * 查询用户的部门数据
     *
     * @param dept the dept
     * @return string
     */
    public String findDeptMsgByDb(Department dept) {
        return findDeptMsgByIdInDb(dept.getId());
    }

    /**
     * 查询用户的部门数据
     *
     * @param deptId the dept id
     * @return string
     */
    public String findDeptMsgByIdInDb(Long deptId) {
        List<Department> all = departmentRepository.findAll();
        if (all.isEmpty()) {
            return topDeptMsg();
        }
        Map<Long, Department> allDeptMap = new HashMap<>(all.size());
        all.forEach(department -> allDeptMap.put(department.getId(), department));

        return createDeptMsg(allDeptMap.get(deptId), allDeptMap);
    }

    /**
     * 查询部门及以上组织架构树
     *
     * @param dept
     * @return
     */
    private String createDeptMsg(Department dept, Map<Long, Department> departmentMap) {
        if (null != topDept && !topDept.isEmpty() && topDeptMsg().equals(dept.getId() + "")) {
            return topDept;
        }
        String msg = dept.getId() + "-";
        if (null != dept.getParent().getId()) {
            msg = msg + recursiveDeptMsg(departmentMap.get(dept.getParent().getId()), departmentMap);
        }

        msg = msg.substring(0, msg.lastIndexOf("-"));

        if (msg.contains("-")) {
            // 重排整个部门
            String[] deptArray = msg.split("-");
            ArrayUtil.reverse(deptArray);
            msg = ArrayUtil.join(deptArray, "-");
        }
        return msg;
    }

    /**
     * 递归获取部门组织结构树
     *
     * @param dept
     * @return
     */
    private String recursiveDeptMsg(Department dept) {
        String msg = dept.getId() + "-";

        if (null != dept.getParent()) {
            msg = msg + recursiveDeptMsg(dept.getParent());
        }
        return msg;
    }

    private String recursiveDeptMsg(Department dept, Map<Long, Department> departmentMap) {
        String msg = dept.getId() + "-";

        if (null != dept.getParent() && null != dept.getParent().getId()) {
            msg = msg + recursiveDeptMsg(departmentMap.get(dept.getParent().getId()));
        }
        return msg;
    }


    /**
     * 获取系统顶级组织机构
     *
     * @return string
     */
    public String topDeptMsg() {
        if (null != topDept && !topDept.isEmpty() && !topDept.equals(TOP_DEPT_DEF)) {
            return topDept;
        }

        Optional<Department> one = departmentRepository.findOne(QDepartment.department.deptType.eq(DepartmentType.UNIVERSAL));
        return one.map(department -> department.getId() + "").orElse("1");
    }
}
