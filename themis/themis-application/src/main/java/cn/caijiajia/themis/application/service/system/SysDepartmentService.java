package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.themis.application.converter.system.SysDepartmentConverter;
import cn.caijiajia.themis.domain.constant.Constants;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Sys department service.
 *
 * @author Vinson
 * @description: 部门机构服务实现类
 * @date 2023 /9/15 15:33
 */
@Slf4j
@Service
public class SysDepartmentService {
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private SysDepartmentConverter sysDepartmentConverter;

    /**
     * 根据机构Id，获取所有子级机构名称路径
     *
     * @param deptIdList 机构Id
     * @return List<DepartmentTreeVo> dept name path
     */
    public List<String> getDeptNamePath(List<Long> deptIdList) {
        // 获取缓存里所有的机构
        final List<DepartmentTreeVo> allDdepartmentTreeVoList = this.querySingleDepartmentTreeByCodes();
        if (CollectionUtils.isEmpty(allDdepartmentTreeVoList)) {
            return Collections.emptyList();
        }
        // dfs遍历树，组装机构名称路径
        List<List<String>> allPathList = new ArrayList<>();
        List<String> currentPathList = new ArrayList<>();
        for (DepartmentTreeVo root : allDdepartmentTreeVoList) {
            // dfs遍历树
            this.dfsDepartmentTreeForDeptNamePath(new HashSet<>(deptIdList), root, currentPathList, allPathList);
        }
        return allPathList.stream()
                .map(path -> String.join(Constants.SEPARATOR, path))
                .collect(Collectors.toList());
    }

    /**
     * dfs遍历树，组装机构名称路径
     *
     * @param deptIdSet       机构Id
     * @param current         当前节点
     * @param currentPathList 当前路径
     * @param allPathList     全部树路径
     */
    private void dfsDepartmentTreeForDeptNamePath(Set<Long> deptIdSet, DepartmentTreeVo current, List<String> currentPathList, List<List<String>> allPathList) {
        if (current == null) {
            return;
        }
        // 找到当前节点
        if (deptIdSet.contains(current.getId())) {
            currentPathList.add(current.getDeptName());
            if (CollectionUtils.isEmpty(current.getChildren())) {
                allPathList.add(new ArrayList<>(currentPathList));
            } else {
                for (DepartmentTreeVo child : current.getChildren()) {
                    this.dfsDepartmentTreeForDeptNamePath(deptIdSet, child, currentPathList, allPathList);
                }
            }
            currentPathList.remove(currentPathList.size() - 1);
        }
    }

    /**
     * 获取部门列表树
     *
     * @return List<DepartmentTreeVo> list
     */
    public List<DepartmentTreeVo> querySingleDepartmentTreeByCodes() {
        // 获取缓存里所有的机构
        List<DepartmentVo> departmentVoList = this.getAllDepartmentVoCache();
        // 构造部门机构树
        return this.toDepartmentTree(departmentVoList);
    }

    /**
     * 根据机构Id查询机构名称
     *
     * @param deptId 机构Id
     * @return String 机构名称
     */
    public String getDeptNameByDeptId(Long deptId) {
        // 获取缓存里所有的机构
        DepartmentVo departmentVo = systemBasisFeignClient.getDepartmentVoById(deptId);
        if (departmentVo == null) {
            return StringUtils.EMPTY;
        }
        return departmentVo.getDeptName();
    }

    /**
     * 获取所有部门列表
     *
     * @return List<DepartmentVo>
     */
    private List<DepartmentVo> getAllDepartmentVoCache() {
        return systemBasisFeignClient.queryAllDepartmentVos();
    }

    /**
     * 构造部门机构树
     *
     * @param departmentVoList 条目列表
     * @return 部门机构树
     */
    private List<DepartmentTreeVo> toDepartmentTree(List<DepartmentVo> departmentVoList) {
        List<DepartmentTreeVo> items = sysDepartmentConverter.toDepartmentTreeVo(departmentVoList);
        if (CollectionUtils.isEmpty(items)) {
            return new ArrayList<>();
        }
        Map<Long, List<DepartmentTreeVo>> map = new HashMap<>();
        List<DepartmentTreeVo> topDeptVoList = new ArrayList<>();
        for (DepartmentTreeVo dept : items) {
            Long parentId = dept.getParentId();
            // 一般只有一个父级为null或0
            if (parentId == null || parentId.equals(0L)) {
                topDeptVoList.add(dept);
                continue;
            }
            if (map.containsKey(parentId)) {
                map.get(parentId).add(dept);
            } else {
                List<DepartmentTreeVo> mapVal = new ArrayList<>();
                mapVal.add(dept);
                map.put(parentId, mapVal);
            }
        }
        // 顶层部门

        this.findChildren(topDeptVoList, map);
        return topDeptVoList;
    }

    /**
     * 递归获取子机构
     *
     * @param curList     curList
     * @param deptTreeMap deptTreeMap
     */
    private void findChildren(List<DepartmentTreeVo> curList, Map<Long, List<DepartmentTreeVo>> deptTreeMap) {
        log.debug("打印当前tree集合：{}", JSON.toJSONString(curList));
        log.debug("打印当前待遍历集合：{}", JSON.toJSONString(deptTreeMap));
        for (DepartmentTreeVo self : curList) {
            Long deptId = self.getId();
            if (deptTreeMap.containsKey(deptId)) {
                List<DepartmentTreeVo> children = deptTreeMap.get(deptId);
                self.setChildren(children);
                findChildren(children, deptTreeMap);
            }
        }
    }

}
