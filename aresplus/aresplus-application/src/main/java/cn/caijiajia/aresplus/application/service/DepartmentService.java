package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.converter.SysDepartmentConverter;
import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
import cn.caijiajia.aresplus.application.service.auth.UserRoleDataAuthService;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.user.DeptUserCountBO;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.DepartmentReq;
import cn.caijiajia.aresplus.dto.resp.userManage.SubDepartmentResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Department service.
 */
@Slf4j
@Service("departmentService")
public class DepartmentService {
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private DepartmentRepository departmentRepository;
    @Resource
    private SysDepartmentConverter sysDepartmentConverter;
    @Resource
    private RedisTemplate<String, String> jsonRedisTemplate;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Resource
    private ModelMapper modelMapper;


    /**
     * Query all departments list.
     *
     * @return the list
     */
    public List<SubDepartmentResponse> queryAllDepartments() {
        List<Department> allDepartments = departmentRepository.getAllDepartments();
        Map<Long, Department> departmentMap = allDepartments.stream().collect(Collectors.toMap(Department::getId, item -> item));

        List<SubDepartmentResponse> subDepartmentResponses = allDepartments.stream().map(item -> {
            SubDepartmentResponse subDepartmentResponse = modelMapper.map(item, SubDepartmentResponse.class);

            if(item.getParentId() != null && departmentMap.get(item.getParentId()) != null){
                String parentDeptCode = departmentMap.get(item.getParentId()).getDeptCode();
                String parentDeptName = departmentMap.get(item.getParentId()).getDeptName();

                subDepartmentResponse.setParentCode(item.getParentId() != null ?
                        parentDeptCode : null);
                subDepartmentResponse.setParentDeptName(item.getParentId() != null ?
                        parentDeptName :null);
            }
            return subDepartmentResponse;
        }).collect(Collectors.toList());

        return subDepartmentResponses;
    }

    /**
     * 获取上级机构IdList
     *
     * @param deptId 机构Id
     * @return the parent departments
     */
    public List<Long> getParentDepartments(Long deptId) {
        List<DepartmentTreeVo> departmentTreeVoList = this.querySingleDepartmentTreeByCodes();
        if (CollectionUtils.isEmpty(departmentTreeVoList)) {
            return Collections.emptyList();
        }
        DepartmentTreeVo departmentTreeVo = departmentTreeVoList.get(0);
        List<Long> deptIdList = new ArrayList<>();
        findPathHelper(departmentTreeVo, deptId, deptIdList);
        return deptIdList;
    }

    /**
     * 遍历树，获取路径
     *
     * @param departmentTreeVo 节点
     * @param targetId         目标Id
     * @param path             路径
     * @return boolean true 找到了目标 false 未找到目标
     */
    private boolean findPathHelper(DepartmentTreeVo departmentTreeVo, Long targetId, List<Long> path) {
        if (departmentTreeVo == null) {
            return false;
        }
        path.add(departmentTreeVo.getId());
        if (Objects.equals(departmentTreeVo.getId(), targetId)) {
            return true;
        }
        List<DepartmentTreeVo> children = departmentTreeVo.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            for (DepartmentTreeVo child : departmentTreeVo.getChildren()) {
                if (findPathHelper(child, targetId, path)) {
                    return true;
                }
            }
        }
        path.remove(path.size() - 1);
        return false;
    }

    /**
     * 获取部门列表树
     *
     * @return List<DepartmentTreeModel> list
     */
    public List<DepartmentTreeVo> querySingleDepartmentTreeByCodes() {
        return this.buildTree(this.getAllDepartmentVo(false));
    }

    /**
     * 获取叶子部门ID集合
     *
     * @param deptIdList 部门Id集合
     * @return List<Long>  过滤后的叶子部门Id集合
     */
    public List<Long> getLeavesDeptIdList(List<Long> deptIdList) {
        // 获取全量部门map
        Map<Long, Long> deptIdParentIdMap = this.getDeptIdParentIdMap();
        // 复制
        List<Long> copyDeptIdList = new ArrayList<>(deptIdList);
        // 过滤出叶子节点
        deptIdList.forEach(deptId -> {
                    Long parentId = deptIdParentIdMap.get(deptId);
                    if (parentId != null) {
                        copyDeptIdList.remove(parentId);
                    }
                }
        );
        return copyDeptIdList;
    }

    /**
     * 获取机构Id、父级机构IdMap
     *
     * @return Map<Long, Long> dept id parent id map
     */
    public Map<Long, Long> getDeptIdParentIdMap() {
        // 获取全量部门缓存
        List<DepartmentTreeVo> departmentTreeVoList = this.getAllDepartmentVo(false);
        if (CollectionUtils.isEmpty(departmentTreeVoList)) {
            return new HashMap<>(0);
        }
        // 转化map
        return departmentTreeVoList.stream()
                .collect(Collectors.toMap(DepartmentTreeVo::getId, dept -> Optional.ofNullable(dept.getParentId()).orElse(-1L), (k1, k2) -> k2));
    }

    /**
     * 获取所有部门列表
     *
     * @param isFlush 是否强刷
     * @return List<Department>
     */
    public List<DepartmentTreeVo> getAllDepartmentVo(boolean isFlush) {
        List<DepartmentTreeVo> redisDeptVos;
        if (!isFlush) {
            String json = jsonRedisTemplate.opsForValue().get(CollectionRedisKey.DepartmentInfo.REDIS_KEY);
            redisDeptVos = JsonUtil.readValue(json, new TypeReference<List<DepartmentTreeVo>>() {
            });
            if (CollectionUtils.isNotEmpty(redisDeptVos)) {
                return redisDeptVos;
            }
        }
        List<Department> departmentList = departmentRepository.getAllDepartments();
        if (CollectionUtils.isEmpty(departmentList)) {
            return null;
        }
        redisDeptVos = departmentList.stream().map(sysDepartmentConverter::toDepartmentTreeVo).collect(Collectors.toList());
        jsonRedisTemplate.opsForValue().set(CollectionRedisKey.DepartmentInfo.REDIS_KEY, JsonUtil.writeValueAsString(redisDeptVos));
        jsonRedisTemplate.expire(CollectionRedisKey.DepartmentInfo.REDIS_KEY, CollectionRedisKey.DepartmentInfo.EXPIRE_TIME, CollectionRedisKey.DepartmentInfo.TIME_UNIT);
        return redisDeptVos;
    }

    /**
     * 构建树
     *
     * @param departmentList 部门
     * @return List<DepartmentTreeVo>  部门树
     */
    public List<DepartmentTreeVo> buildTree(List<DepartmentTreeVo> departmentList) {
        if (CollectionUtils.isEmpty(departmentList)) {
            return new ArrayList<>();
        }
        // 准备map
        Map<Long, DepartmentTreeVo> idAndDepartmentMap = departmentList.stream()
                .collect(Collectors.toMap(DepartmentTreeVo::getId, department -> department, (k1, k2) -> k1));
        // 树
        List<DepartmentTreeVo> treeList = new ArrayList<>();
        // 遍历组树
        for (DepartmentTreeVo department : departmentList) {
            Long parentId = department.getParentId();
            DepartmentTreeVo parent = idAndDepartmentMap.get(parentId);
            if (parent == null) {
                // 根节点不存在（没有父节点，则当前即为父节点）
                treeList.add(department);
            } else {
                // 根节点存在（有父节点，则添加到子级）
                List<DepartmentTreeVo> children = parent.getChildren();
                if (children == null) {
                    children = new ArrayList<>();
                }
                children.add(department);
                parent.setChildren(children);
            }
        }
        return treeList;
    }

    /**
     * 根据部门code获取部门信息
     *
     * @param deptCode the dept code
     * @return department vo by dept code
     */
    public DepartmentTreeVo getDepartmentVoByDeptCode(String deptCode) {
        List<DepartmentTreeVo> list = getAllDepartmentVo(false);
        return list.stream().filter(dept -> Objects.equals(dept.getDeptCode(), deptCode)).findFirst().orElse(null);
    }

    /**
     * 获取子部门和自身-无tree结构
     *
     * @param id the id
     * @return sub and self department by dept id
     */
    public List<DepartmentTreeVo> getSubAndSelfDepartmentByDeptId(Long id) {
        List<DepartmentTreeVo> list = getAllDepartmentVo(false);

        return recursionSubAndSelfDepartmentByDeptId(id,list);
    }

    /**
     * 递归获取子部门和自身
     * @param id
     * @param list
     */
    private List<DepartmentTreeVo> recursionSubAndSelfDepartmentByDeptId(Long id,List<DepartmentTreeVo> list){
        List<DepartmentTreeVo> allDepartments = new ArrayList<>();
        DepartmentTreeVo departmentTreeVo = list.stream().filter(dept -> Objects.equals(dept.getId(), id)).findFirst().orElse(null);
        if (departmentTreeVo != null) {
            allDepartments.add(departmentTreeVo);
            List<DepartmentTreeVo> tempDepartments = list.stream().filter(dept -> Objects.equals(dept.getParentId(), departmentTreeVo.getId())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(tempDepartments)){
                for(DepartmentTreeVo vo : tempDepartments){
                    allDepartments.addAll(getSubAndSelfDepartmentByDeptId(vo.getId()));
                }
            }
        }

        return allDepartments;
    }

    /**
     * 获取子部门和自身-有tree结构
     *
     * @param id the id
     * @return list
     */
    public List<DepartmentTreeVo> getSubAndSelfDepartmentTreeByDeptId(Long id){

        return this.buildTree(getSubAndSelfDepartmentByDeptId(id));
    }

    /**
     * 根据部门id获取部门信息
     *
     * @param id the id
     * @return DepartmentVo department vo by id
     */
    public DepartmentVo getDepartmentVoById(Long id) {
        List<DepartmentTreeVo> list = this.getAllDepartmentVo(false);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        // 获取部门信息
        DepartmentTreeVo departmentTreeVo = list.stream().filter(dept -> Objects.equals(dept.getId(), id)).findFirst().orElse(null);
        // 转换
        return sysDepartmentConverter.departmentTree2DepartmentVo(departmentTreeVo);
    }

    /**
     * 根据部门id获取部门信息
     *
     * @param id   the id
     * @param list the list
     * @return department vo cache by id
     */
    public DepartmentVo getDepartmentVoCacheById(Long id,List<DepartmentVo> list) {

        return list.stream().filter(dept -> Objects.equals(dept.getId(), id)).findFirst().orElse(null);
    }

    /**
     * Query all department vos list.
     *
     * @return the list
     */
    public List<DepartmentVo> queryAllDepartmentVos() {
        List<DepartmentTreeVo> allDepartments = getAllDepartmentVo(false);
        return sysDepartmentConverter.departmentTree2DepartmentVo(allDepartments);
    }

    /**
     * 获取机构用户缓存
     *
     * @param isFlush 是否刷新
     * @return Map<Long, Integer> map
     */
    public Map<Long, Integer> queryDeptUserCountCacheMap(boolean isFlush) {
        List<DeptUserCountBO> deptUserCountBO = this.queryDeptUserCountCache(isFlush);
        if (CollectionUtils.isEmpty(deptUserCountBO)) {
            return null;
        }
        return deptUserCountBO.stream()
                .collect(Collectors.toMap(DeptUserCountBO::getDeptId, DeptUserCountBO::getNum, (v1, v2) -> v2));
    }

    /**
     * 获取机构用户缓存
     *
     * @param isFlush 是否刷新
     * @return List<DeptUserCountBO> list
     */
    public List<DeptUserCountBO> queryDeptUserCountCache(boolean isFlush) {
        String key = CollectionRedisKey.DepartmentCountInfo.REDIS_KEY;
        List<DeptUserCountBO> deptUserCountBO;
        if (!isFlush) {
            String json = jsonRedisTemplate.opsForValue().get(key);
            deptUserCountBO = JsonUtil.readValue(json, new TypeReference<List<DeptUserCountBO>>() {
            });
            if (CollectionUtils.isNotEmpty(deptUserCountBO)) {
                return deptUserCountBO;
            }
        }
        deptUserCountBO = plcUserMapper.countByDeptId();
        if (CollectionUtils.isEmpty(deptUserCountBO)) {
            return null;
        }
        // 写入缓存
        jsonRedisTemplate.opsForValue().set(key, JsonUtil.writeValueAsString(deptUserCountBO));
        jsonRedisTemplate.expire(key, CollectionRedisKey.DepartmentCountInfo.EXPIRE_TIME, CollectionRedisKey.DepartmentCountInfo.TIME_UNIT);
        return deptUserCountBO;
    }

    /**
     * 获取数据权限下的机构
     *
     * @param req       req
     * @param userModel userModel
     * @return List<DepartmentTreeVo> list
     */
    public List<DepartmentTreeVo> queryDepartmentTree(DepartmentReq req, UserModel userModel) {
        boolean isFlush = CommonFlag.YES.getCode().equals(req.getIsFlush());
        // 全部
        if (userRoleDataAuthService.isDataAuthAll(userModel)) {
            List<DepartmentTreeVo> list = this.getAllDepartmentVo(isFlush);
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            Map<Long, Integer> deptUserCountMap = this.queryDeptUserCountCacheMap(isFlush);
            return this.assembleDepartment(req, list, deptUserCountMap);
        }
        // 当前机构与子结构
        if (userRoleDataAuthService.isDataAuthDepartment(userModel)) {
            List<DepartmentTreeVo> list = this.getAllDepartmentVo(isFlush);
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            Set<Long> deptIdByDataAuthList = this.getCurrentAndSubDepartmentId(userModel.getUserName(),
                    userModel.getDeptId(),
                    userModel.getIsAdmin(),
                    list);
            List<DepartmentTreeVo> departmentTreeVoList = list.stream()
                    .filter(departmentVo -> deptIdByDataAuthList.contains(departmentVo.getId()))
                    .collect(Collectors.toList());
            Map<Long, Integer> deptUserCountMap = this.queryDeptUserCountCacheMap(isFlush);
            return this.assembleDepartment(req, departmentTreeVoList, deptUserCountMap);
        }
        // 本人
        if (userRoleDataAuthService.isDataAuthSelf(userModel)) {
            List<DepartmentTreeVo> list = this.getAllDepartmentVo(isFlush);
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            Optional<DepartmentTreeVo> departmentTreeVoOptional = list.stream()
                    .filter(item -> userModel.getDeptId().equals(item.getId()))
                    .findFirst();
            if(!departmentTreeVoOptional.isPresent()){
                return Collections.emptyList();
            }
            List<DepartmentTreeVo> departmentTreeVoList = Collections.singletonList(departmentTreeVoOptional.get());
            Map<Long, Integer> deptUserCountMap = this.queryDeptUserCountCacheMap(isFlush);
            return this.assembleDepartment(req, departmentTreeVoList, deptUserCountMap);
        }
        throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
    }

    /**
     * 获取当前机构以及子机构
     *
     * @param currentUserName currentUserName
     * @param currentDeptId   currentDeptId
     * @param currentIsAdmin  currentIsAdmin
     * @param list            list
     * @return Set<Long> current and sub department id
     */
    public Set<Long> getCurrentAndSubDepartmentId(String currentUserName, Long currentDeptId,
                                                  Integer currentIsAdmin, List<DepartmentTreeVo> list) {
        Set<Long> ownerDeptIdSet = new HashSet<>();
        // 机构负责人
        List<Long> ownerDeptIdList = list.stream()
                .filter(dept -> currentUserName.equals(dept.getDeptOwnerUserName()))
                .map(DepartmentTreeVo::getId)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(ownerDeptIdList)) {
            ownerDeptIdList.forEach(deptId -> ownerDeptIdSet.addAll(this.getSubDeptIdByParentDeptId(deptId, list)));
        }
        // 是否是管理员
        if (CommonFlag.YES.getCodeIntValue().equals(currentIsAdmin)) {
            Set<Long> deptIds = this.getSubDeptIdByParentDeptId(currentDeptId, list);
            ownerDeptIdSet.addAll(deptIds);
        }
        return ownerDeptIdSet;
    }

    /**
     * 获取子级机构
     *
     * @param currentDeptId        当前机构Id
     * @param departmentTreeVoList 所有机构
     * @return List<Long>
     */
    private Set<Long> getSubDeptIdByParentDeptId(Long currentDeptId, List<DepartmentTreeVo> departmentTreeVoList) {
        Set<Long> subDepartmentIdSet = new HashSet<>();
        if (null == currentDeptId) {
            return subDepartmentIdSet;
        }
        subDepartmentIdSet.add(currentDeptId);
        Set<Long> subDepartmentTreeVoList = departmentTreeVoList.stream()
                .filter(dept -> currentDeptId.equals(dept.getParentId()))
                .map(DepartmentTreeVo::getId)
                .collect(Collectors.toSet());
        for (Long deptId : subDepartmentTreeVoList) {
            subDepartmentIdSet.addAll(this.getSubDeptIdByParentDeptId(deptId, departmentTreeVoList));
        }
        return subDepartmentIdSet;
    }

    /**
     * 组装机构树
     *
     * @param req                  req
     * @param departmentTreeVoList 机构树缓存
     * @param deptUserCountMap     机构下人数统计
     * @return List<DepartmentTreeVo>
     */
    private List<DepartmentTreeVo> assembleDepartment(DepartmentReq req, List<DepartmentTreeVo> departmentTreeVoList, Map<Long, Integer> deptUserCountMap) {
        // 补充额外信息
        departmentTreeVoList.forEach(departmentTreeVo -> departmentTreeVo.setDeptUserCount(deptUserCountMap.getOrDefault(departmentTreeVo.getId(), 0)));
        // 是否需要转树结构
        String isNeedTree = req.getIsNeedTree();
        if (CommonFlag.YES.getCode().equals(isNeedTree)) {
            // 转树结构
            List<DepartmentTreeVo> departmentTreeList = this.buildTree(departmentTreeVoList);
            // 累加用户人数数据
            departmentTreeList.parallelStream().forEach(this::calculateDeptUserCounts);
            return departmentTreeList;
        }
        // 不需要转树结构（注意非树结构，不会累加用户人数数据）
        return departmentTreeVoList;
    }

    /**
     * 计算机构用户统计
     *
     * @param root 根节点
     */
    public void calculateDeptUserCounts(DepartmentTreeVo root) {
        // 如果节点有子节点，遍历它们并递归调用此方法
        if (CollectionUtils.isNotEmpty(root.getChildren())) {
            for (DepartmentTreeVo child : root.getChildren()) {
                this.calculateDeptUserCounts(child);
            }
        }
        // 计算当前节点的用户数：如果没有子节点或已经计算过，则直接使用节点自身的用户数；
        // 否则，累加所有子节点的用户数
        int totalChildUserCount = root.getChildren() == null ? 0 : root.getChildren().stream()
                .mapToInt(DepartmentTreeVo::getDeptUserCount)
                .sum();
        // 设置当前节点的用户数为自身用户数加上所有子节点的用户数
        root.setDeptUserCount(root.getDeptUserCount() + totalChildUserCount);
    }

    /**
     * 根据id查询机构名称
     * @param ids 机构id集合
     * @return Map<Long, String>
     */
    public Map<Long, String> queryNamesByIds(List<Long> ids){
        return departmentRepository.queryNamesByIds(ids);
    }

    /**
     * 根据公司Code获取第一个部门负责人
     *
     * @param companyCode 公司Code
     * @return Long
     */
    public Long getDeptOwnerIdByCompanyCode(String companyCode) {
        List<Long> leavesDeptIdList = this.getDeptIdByCompanyCode(companyCode);
        if (CollectionUtils.isEmpty(leavesDeptIdList)) {
            log.info("getDeptOwnerIdByCompanyCode no leavesDeptIdList,companyCode:{}", companyCode);
            return null;
        }
        // 查询获取所有机构中第一个部门的owner
        return plcUserMapper.selectDeptOwnerIdByDeptIds(leavesDeptIdList);
    }

    /**
     * 根据公司Code获取相关的机构ID
     *
     * @param companyCode 公司Code
     * @return List<Long>
     */
    public List<Long> getDeptIdByCompanyCode(String companyCode) {
        // 根据公司Code获取公司部门信息
        List<Long> deptIdList = plcOutSourceCompanyMapper.findDeptIdByCompanyCodeAndArchive(companyCode, CommonFlag.NO.getCode());
        if (CollectionUtils.isEmpty(deptIdList)) {
            log.info("no deptIdList,companyCode:{}", companyCode);
            return Collections.emptyList();
        }
        // 查询
        return this.getLeavesDeptIdList(deptIdList);
    }

    /**
     * queryDepartmentLikeName
     * @param deptName deptName
     * @return List<SubDepartmentResponse>
     */
    public List<SubDepartmentResponse> queryDepartmentLikeName(String deptName) {
        // 根据机构名模糊查询，取前20条
        List<Department> departments = departmentRepository.queryDepartmentLikeName(deptName);
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        return modelMapper.map(departments, listType);
    }
}
