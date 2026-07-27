package cn.caijiajia.aresplus.application.service.user;

import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.dto.req.user.OrgUserQueryReq;
import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 机构权限查询服务
 *
 * @author Steve
 * @date 2020/12/10 10:12
 */

@Service
@Slf4j
public class OrgAuthQueryService {

    @Resource
    private DepartmentService departmentService;
    @Resource
    private UserRepository userRepository;
    @Resource
    private DepartmentRepository departmentRepository;


    /**
     * 查询当前用户所在机构及子机构下的所有用户（不包含本人）
     *
     * @param req req
     * @return List<String>
     */
    public List<String> usersUnderTree(OrgUserQueryReq req) {
        // 1) 当前用户
        List<PlcUser> found = userRepository.findByUserName(req.getUserName());
        PlcUser me = (found == null || found.isEmpty()) ? null : found.get(0);
        if (me == null) return Collections.emptyList();

        boolean includeCurrentDept = !Boolean.FALSE.equals(req.getIncludeCurrentDept());

        // 2) 分别按三个开关计算范围（去重）
        Set<Long> deptScope = new HashSet<>();

        // 2.1 本人所在机构及子机构
        if (includeCurrentDept && me.getDeptId() != null) {
            List<DepartmentTreeVo> subs = departmentService.getSubAndSelfDepartmentByDeptId(me.getDeptId());
            if (subs != null) subs.forEach(d -> deptScope.add(d.getId()));
        }

        // 3) 查询用户名集合（按租户）；若范围为空直接返回空
        if (deptScope.isEmpty()) return Collections.emptyList();

        List<String> users = userRepository.findAllUserNamesByDeptIds(deptScope);
        if (users == null) return Collections.emptyList();

        // 4) 去重并排除本人（只返回“组员”）
        final String self = me.getUserName();
        return users.stream()
                .filter(u -> !Objects.equals(u, self))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 根据 userName 判断其当前所属机构是否为负责人
     * 规则：plc_user.dept_id -> plc_department.id，对比 dept_owner_user_name
     *
     * @param userName userName
     * @return boolean
     */
    public boolean isOrgLeaderByUser(String userName) {
        log.info("userName:{}", userName);
        if (userName == null) {
            return false;
        }

        // 1) 查当前用户
        List<PlcUser> found = userRepository.findByUserName(userName);
        PlcUser me = (found == null || found.isEmpty()) ? null : found.get(0);
        if (me == null || me.getDeptId() == null) {
            return false;
        }

        Long deptId = me.getDeptId();

        // 2) 查机构信息（只取 ENABLED）
        Department dept = departmentRepository.queryDepartmentById(deptId);
        if (dept == null || dept.getDeptOwnerUserName() == null) {
            return false;
        }

        // 3) 对比机构负责人用户名
        return userName.equals(dept.getDeptOwnerUserName());
    }
}
