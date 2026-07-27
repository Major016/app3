package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CollectionType;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.QDepartment;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.response.SubDepartmentResponse;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import com.alibaba.fastjson.JSON;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: Duchao
 * @Description: 只针对机构上下级是1：1的场景 或 M:N
 * @Date 10:06 2021/07/25
 */
@Slf4j
@Service("departmentService")
public class DepartmentService {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);
    @Autowired
    DepartmentRepository departmentRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    /**
     * 向下查找子级
     */
    public List<Department> getParentIdBySubDepartments(Long id) {
        List<Department> allDepartments = new ArrayList<>();
        Department tempDepartment = departmentRepository.getOne(id);
        if (null != tempDepartment){
            allDepartments.add(tempDepartment);
            List<Department> tempSubDepartments = departmentRepository.getDepartCodeBySubDepartments(tempDepartment.getDeptCode());
            for (Department d:tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartments(d.getId()));
            }
        }
        return allDepartments;
    }

    public List<Department> getParentIdBySubDepartmentsV2(Long id) {
        List<Department> allDepartments = new ArrayList<>();
        Department tempDepartment = departmentRepository.findById(id).orElse(null);
        if (null != tempDepartment) {
            allDepartments.add(tempDepartment);
            List<Department> tempSubDepartments = departmentRepository.getDepartCodeBySubDepartments(tempDepartment.getDeptCode());
            for (Department d : tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartmentsV2(d.getId()));
            }
        }
        return allDepartments;
    }

    /**
     * 向下查找子级（返回id）
     */
    public List<Long> getParentIdBySubDepartmentsId(Long id) {
        List<Long> allDepartments = new ArrayList<>();
        if (null != id){
            allDepartments.add(id);
            List<Long> tempSubDepartments = departmentRepository.getIdBySubDepartments(id);
            for (Long d:tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartmentsId(d));
            }
        }
        return allDepartments;
    }

    /**
     * 向下查找子级（返回id）
     */
    public List<Long> getParentIdBySubDepartmentsId(Long id, Boolean isParent) {
        List<Long> allDepartments = new ArrayList<>();
        if (null != id){
            if (Boolean.TRUE.equals(isParent)) {
                allDepartments.add(id);
            }
            List<Long> tempSubDepartments = departmentRepository.getIdBySubDepartments(id);
            for (Long d:tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartmentsId(d));
            }
        }
        return allDepartments;
    }

    public List<SubDepartmentResponse> queryDepartment(String deptName) {
        // 根据机构名模糊查询，取前20条
        Page<Department> departmentPage;
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        if(StringUtils.isNotEmpty(deptName)){
            QDepartment department = QDepartment.department;
            departmentPage = departmentRepository.findAll(department.deptName.like(deptName + "%"), pageRequest);
        }else {
            departmentPage = departmentRepository.findAll(pageRequest);
        }
        List<Department> departments = departmentPage.getContent();
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> list = modelMapper.map(departments, listType);
        return list;
    }

    public List<SubDepartmentResponse> departmentForOuter(String deptType, UserModel userModel) {
        BooleanBuilder builder = new BooleanBuilder();
        if (Objects.equals(deptType, "TEL")) {
            builder.and(QDepartment.department.deptType.in(DepartmentType.TEL, DepartmentType.UNIVERSAL));
        } else {
            builder.and(QDepartment.department.deptType.in(DepartmentType.OUTER));
            builder.and(QDepartment.department.deptStatus.eq(CommonState.ENABLED));
        }
        Iterable<Department> all = departmentRepository.findAll(builder);
        List<Department> departments = IterableUtils.toList(all);
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        return modelMapper.map(departments, listType);
    }


    public List<SubDepartmentResponse> queryDepartmentsByOwner(UserModel userModel) {
        List<Department> depts;
        List<Long> aresWorkOrderQARoleId = configs.getAresWorkOrderQARoleId();
        Set<Long> roleIds = userModel.getRoleIds();
        List<Long> QArole = aresWorkOrderQARoleId.stream().filter(v -> roleIds.contains(v)).collect(Collectors.toList());
        //是否工单质检员
        if(!CollectionUtils.isEmpty(QArole)){
            Iterable<Department> all = departmentRepository.findAll(QDepartment.department.deptStatus.eq(CommonState.ENABLED));
            depts = IterableUtils.toList(all);
        }else {
            List<Department> departments = new ArrayList<>();
            Iterable<Department> all1 = departmentRepository.findAll(QDepartment.department.deptOwnerUserName.eq(userModel.getUserName()));
            if (userModel.getIsAdmin() == 1 || !IterableUtils.isEmpty(all1)) {
                if (userModel.getIsAdmin() == 1) {
                    List<Long> deptIds = userModel.getDeptIds();
                    Iterable<Department> all = departmentRepository.findAll(QDepartment.department.id.in(deptIds));
                    departments.addAll(IterableUtils.toList(all));
                }
                //查询机构负责人下的机构
                if (!IterableUtils.isEmpty(all1)){
                    List<Department> departments1 = IterableUtils.toList(all1);
                    for (Department department : departments1) {
                        Iterable<Department> allDept = departmentRepository.findAll(QDepartment.department.deptCode.like(department.getDeptCode() + "%"));
                        if (!IterableUtils.isEmpty(allDept)){
                            departments.addAll(IterableUtils.toList(allDept));
                        }
                    }
                }
            }
            Long deptId = userModel.getDeptId();
            Department department = departmentRepository.findDepartmentById(deptId);
            departments.add(department);
            depts = departments.stream().distinct().collect(Collectors.toList());
        }
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> resList = modelMapper.map(depts, listType);
        return resList;
    }

    public List<Department> queryDepartmentByIdList(List<Long> deptIdList){
        return departmentRepository.findAllById(deptIdList);
    }

    public Optional<Department> queryById(Long deptId) {
        return departmentRepository.findById(deptId);
    }

    /**
     * 获取上级机构IdList
     *
     * @param deptId 机构Id
     * @param deptIdList
     * @param deepCount 深度统计
     */
    public void getParentDepartments(Long deptId, List<Long> deptIdList, Integer deepCount) {
        deptIdList.add(deptId);
        // protect
        final int deepMax = 1000;
        if (deepCount++ > deepMax) {
            return;
        }
        Optional<Department> departmentOptional = departmentRepository.findById(deptId);
        if (departmentOptional.isPresent()) {
            Department department = departmentOptional.get();
            Department parentDepartment = department.getParent();
            if (parentDepartment != null) {
                Long parentDeptId = parentDepartment.getId();
                this.getParentDepartments(parentDeptId, deptIdList, deepCount);
            }
        }
    }

    /**
     * 根据机构Id获取机构名称
     *
     * @param deptId 机构Id
     * @return String
     */
    public String getDepartmentNameByDeptId(Long deptId) {
        Optional<Department> departmentOptional = departmentRepository.findById(deptId);
        return departmentOptional.map(Department::getDeptName).orElse(null);
    }

    /**
     * 获取本级及以下机构-数据权限
     *
     * @param userModel userModel
     * @return List<SubDepartmentResponse>
     */
    public List<SubDepartmentResponse> getSubDepartment(UserModel userModel) {

        List<DepartmentVo> list = systemBasisFeignClient.queryAllDepartmentVos();

        if (userRoleDataAuthService.isDataAuthAll(userModel)) {
            return assembleDepartmentResponse(list,list);
        }
        if (userRoleDataAuthService.isDataAuthDepartment(userModel)) {
            Set<Long> deptIdList = getCurrentAndSubDepartmentId(userModel,list);
            if (CollectionUtils.isEmpty(deptIdList)) {
                return Collections.emptyList();
            }
            List<DepartmentVo> departments = list.stream().filter(departmentVo -> deptIdList.contains(departmentVo.getId())).collect(Collectors.toList());
            return this.assembleDepartmentResponse(departments,list);
        }
        List<DepartmentVo> departments = list.stream().filter(departmentVo -> userModel.getDeptId().equals(departmentVo.getId())).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(departments)){
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_CODE, ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_MSG);
        }

        return this.assembleDepartmentResponse(departments,list);
    }

    public Set<Long> getCurrentAndSubDepartmentId(UserModel userModel,List<DepartmentVo> list) {
        Set<Long> ownerDeptIdSet = new HashSet<>();
        log.info("userModel:{}", JSON.toJSONString(userModel));
        log.info("list:{}",JSON.toJSONString(list));
        List<Long> ownerDeptIdList = list.stream().filter(dept -> userModel.getUserName().equals(dept.getDeptOwnerUserName())).map(DepartmentVo::getId).collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(ownerDeptIdList)) {
            ownerDeptIdList.forEach(deptId -> ownerDeptIdSet.addAll(getParentIdBySubDepartmentsIdCache(deptId,list)));
        }
        if (CommonFlag.YES.getCode().equals(userModel.getIsAdmin())) {
            List<Long> deptIds = getParentIdBySubDepartmentsIdCache(userModel.getDeptId(),list);
            ownerDeptIdSet.addAll(deptIds);
        }
        return ownerDeptIdSet;
    }


    private List<Long> getParentIdBySubDepartmentsIdCache(Long deptId,List<DepartmentVo> list){
        List<Long> allDepartments = new ArrayList<>();
        if (null != deptId){
            allDepartments.add(deptId);
            List<Long> tempSubDepartments = list.stream().filter(dept -> deptId.equals(dept.getParentId())).map(DepartmentVo::getId).collect(Collectors.toList());
            for (Long d:tempSubDepartments) {
                allDepartments.addAll(getParentIdBySubDepartmentsIdCache(d,list));
            }
        }
        return allDepartments;
    }

    /**
     * 组装机构信息
     *
     * @param departmentList 部门
     * @return List<SubDepartmentResponse>
     */
    private List<SubDepartmentResponse> assembleDepartmentResponse(List<DepartmentVo> departmentList,List<DepartmentVo> allDept) {
        Map<Long, DepartmentVo> departmentMap = allDept.stream().collect(Collectors.toMap(DepartmentVo::getId, item -> item));

        return departmentList.stream()
                .map(department -> {
                    SubDepartmentResponse subDepartmentResponse = new SubDepartmentResponse();
                    subDepartmentResponse.setId(department.getId());
                    subDepartmentResponse.setDeptName(department.getDeptName());
                    subDepartmentResponse.setDeptCode(department.getDeptCode());
                    subDepartmentResponse.setDeptType(DepartmentType.valueOf(department.getDeptType()));
                    subDepartmentResponse.setDeptStatus(CommonState.ENABLED);
                    subDepartmentResponse.setDescription(department.getDescription());
                    subDepartmentResponse.setDeptOwnerUserName(department.getDeptOwnerUserName());
                    Optional.ofNullable(department.getParentId())
                            .ifPresent(parentId -> {
                                DepartmentVo parent = departmentMap.get(parentId);
                                subDepartmentResponse.setParentId(parent.getId());
                                subDepartmentResponse.setParentDeptName(parent.getDeptName());
                            });
                    return subDepartmentResponse;
                })
                .collect(Collectors.toList());
    }

    public ResponseEntity<List<DepartmentVo>> getCurrentDepartment(String deptType,String collectionType,UserModel userModel) {
        if (!Objects.equals(deptType, "TEL_ALL")&&org.apache.commons.collections4.CollectionUtils.isEmpty(userModel.getDataAuthDeptIds())) {
            logger.info("deptIds is null,userId:{}", userModel.getUserId());
            return ResponseEntity.ok().body(Collections.emptyList());
        }
        List<DepartmentVo> departments = systemBasisFeignClient.queryAllDepartmentVos();
        List<DepartmentVo> depts=departments.stream().filter(x->x.getId().equals(userModel.getDeptId())).collect(Collectors.toList());
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(depts)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前未查询到您的组织结构！");
        }
        List<DepartmentVo> list = new ArrayList<>();
        if (Objects.equals(deptType, "TEL")&& CollectionType.ASSIST.name().equals(collectionType)) {
            list.addAll(departments.stream().filter(departmentVo -> userModel.getDataAuthDeptIds().contains(departmentVo.getId())).collect(Collectors.toList()));
        }else if (Objects.equals(deptType, "TEL_ALL")&& CollectionType.ASSIST.name().equals(collectionType)) {
            list.addAll(departments);
        }else if (Objects.equals(deptType, "OUTER")&& CollectionType.MAJOR.name().equals(collectionType)) {
            list.addAll(departments.stream().filter(departmentVo -> (userModel.getDataAuthDeptIds().contains(departmentVo.getId())&&Objects.equals(departmentVo.getDeptType(), DepartmentType.OUTER.name()))).collect(Collectors.toList()));
        }else if (Objects.equals(deptType, "OUTER")&& CollectionType.ASSIST.name().equals(collectionType)) {
            list.addAll(departments.stream().filter(departmentVo -> userModel.getDataAuthDeptIds().contains(departmentVo.getId())).collect(Collectors.toList()));
        } else if (Objects.equals(deptType, DepartmentType.MEDIATION.name()) && CollectionType.ASSIST.name().equals(collectionType)) {
            // 调解
            list.addAll(departments.stream().filter(departmentVo -> DepartmentType.MEDIATION.name().equals(departmentVo.getDeptType())
                    && userModel.getDataAuthDeptIds().contains(departmentVo.getId())).collect(Collectors.toList()));
        }

        if(org.apache.commons.collections4.CollectionUtils.isEmpty(list)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前未查询到您的组织结构！");
        }
        return ResponseEntity.ok().body(list);
    }

    /**
     * 获取所有的部门
     *
     * @return List<DepartmentVo>
     */
    public List<DepartmentVo> queryAllDepartmentVos() {
        return systemBasisFeignClient.queryAllDepartmentVos();
    }

    /**
     * 获取机构负责人，是当前用户的部门
     *
     * @param departmentVoList departmentVoList
     * @param userName         用户名
     * @return List<Long>
     */
    public List<Long> getOwnerDepartment(List<DepartmentVo> departmentVoList, String userName) {
        return departmentVoList.stream()
                .filter(departmentVo -> userName.equals(departmentVo.getDeptOwnerUserName()))
                .map(DepartmentVo::getId)
                .collect(Collectors.toList());
    }

    /**
     * 获取父级机构、子级机构Map
     *
     * @param departmentVoList 部门
     * @return Map<Long, List < Long>>
     */
    public Map<Long, List<Long>> getParentIdAndChildrenMap(List<DepartmentVo> departmentVoList) {
        return departmentVoList.stream()
                .filter(departmentVo -> departmentVo.getParentId() != null)
                .collect(Collectors.groupingBy(DepartmentVo::getParentId, Collectors.mapping(DepartmentVo::getId, Collectors.toList())));
    }

    /**
     * 获取当前机构 & 子机构Id
     *
     * @param parentIdAndChildrenMap 父级机构、子级机构Map
     * @param currentDeptId          当前机构Id
     * @return 当前机构Id&当前机构Id的子级Id
     */
    public Set<Long> getCurrentAndChildDeptId(Map<Long, List<Long>> parentIdAndChildrenMap, Long currentDeptId) {
        Set<Long> currentDeptAndChildrenSet = new HashSet<>();
        this.getCurrentAndChildDeptId(parentIdAndChildrenMap, currentDeptId, currentDeptAndChildrenSet);
        return currentDeptAndChildrenSet;
    }

    /**
     * 获取当前机构 & 子机构Id
     *
     * @param parentIdAndChildrenMap     父级机构、子级机构Map
     * @param currentDeptId              当前机构Id
     * @param deptCurrentAndChildrenList 当前机构Id&当前机构Id的子级Id
     */
    public void getCurrentAndChildDeptId(Map<Long, List<Long>> parentIdAndChildrenMap, Long currentDeptId, Set<Long> deptCurrentAndChildrenList) {
        deptCurrentAndChildrenList.add(currentDeptId);
        List<Long> childDeptIdList = parentIdAndChildrenMap.get(currentDeptId);
        if (CollectionUtils.isEmpty(childDeptIdList)) {
            logger.info("search dept ent, deptCurrentAndChildrenList:{}", deptCurrentAndChildrenList);
            return;
        }
        deptCurrentAndChildrenList.addAll(childDeptIdList);
        childDeptIdList.forEach(childDeptId -> this.getCurrentAndChildDeptId(parentIdAndChildrenMap, childDeptId, deptCurrentAndChildrenList));
    }

    /**
     * 获取叶子部门ID集合
     *
     * @param deptIdList 部门Id集合
     * @return List<Long> 过滤后的叶子部门Id集合
     */
    public List<Long> getLeavesDeptIdList(Collection<Long> deptIdList) {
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
     * @return Map<Long, Long>
     */
    public Map<Long, Long> getDeptIdParentIdMap() {
        // 获取全量部门缓存
        List<DepartmentVo> departments = systemBasisFeignClient.queryAllDepartmentVos();
        if (CollectionUtils.isEmpty(departments)) {
            return new HashMap<>(0);
        }
        // 转化map
        return departments.stream()
                .collect(Collectors.toMap(DepartmentVo::getId, dept -> Optional.ofNullable(dept.getParentId()).orElse(-1L), (k1, k2) -> k2));
    }
}
