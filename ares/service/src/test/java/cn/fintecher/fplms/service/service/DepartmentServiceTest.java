package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.QDepartment;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.utils.INameConvertEnumUtils;
import com.querydsl.core.types.Predicate;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@PrepareForTest({INameConvertEnumUtils.class})
@RunWith(PowerMockRunner.class)
public class DepartmentServiceTest {
    @InjectMocks
    private DepartmentService departmentService;

    @Mock
    private UserRoleDataAuthService userRoleDataAuthService;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private SystemBasisFeignClient systemBasisFeignClient;

    @Mock
    private ModelMapper modelMapper;
    @Mock
    private Configs configs;

	@Test
    public void getParentIdBySubDepartments() {
        Long id = 123L;
        Department tempDepartment = new Department();
        tempDepartment.setDeptCode("123");
        when(departmentRepository.getOne(id)).thenReturn(tempDepartment);
        when(departmentRepository.getOne(1L)).thenReturn(null);

        List<Department> list = new ArrayList<>();
        Department department = new Department();
        department.setId(1L);
        list.add(department);
        when(departmentRepository.getDepartCodeBySubDepartments(tempDepartment.getDeptCode())).thenReturn(list);

        departmentService.getParentIdBySubDepartments(id);


    }


    @Test
    public void getParentIdBySubDepartmentsV2() {
        Long id = 123L;
        Department tempDepartment = new Department();
        tempDepartment.setDeptCode("123");
        when(departmentRepository.findById(id)).thenReturn(Optional.of(tempDepartment));
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());
        List<Department> list = new ArrayList<>();
        Department department = new Department();
        department.setId(1L);
        list.add(department);
        when(departmentRepository.getDepartCodeBySubDepartments(tempDepartment.getDeptCode())).thenReturn(list);
        departmentService.getParentIdBySubDepartmentsV2(id);
    }


    @Test
    public void getParentIdBySubDepartmentsId() {
        Long id = 123L;
        List<Long> list = new ArrayList<>();
        list.add(1L);
        when(departmentRepository.getIdBySubDepartments(id)).thenReturn(list);
        when(departmentRepository.getIdBySubDepartments(1L)).thenReturn(new ArrayList<>());
        departmentService.getParentIdBySubDepartmentsId(id);
    }


    @Test
    public void getParentIdBySubDepartmentsIdTwo() {
        Long id = 123L;
        Boolean isParent = true;
        List<Long> list = new ArrayList<>();
        list.add(1L);
        when(departmentRepository.getIdBySubDepartments(id)).thenReturn(list);
        when(departmentRepository.getIdBySubDepartments(1L)).thenReturn(new ArrayList<>());

        departmentService.getParentIdBySubDepartmentsId(id, isParent);
    }

    @Test
    public void queryDepartment() {
        String deptName = "123";
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"));
        QDepartment department = QDepartment.department;

        List<Department> list = new ArrayList<>();
        Department department1 = new Department();
        department1.setId(1L);
        list.add(department1);
        Pageable pageable = new PageRequest(0, 20, Sort.Direction.ASC, "id");

        Page<Department> departmentPage = new PageImpl<>(list, pageable, 1L);
        when(departmentRepository.findAll(department.deptName.like(deptName + "%"), pageRequest)).thenReturn(departmentPage);

        when(departmentRepository.findAll(pageRequest)).thenReturn(departmentPage);

        departmentService.queryDepartment(deptName);

        departmentService.queryDepartment(null);


    }


    @Test
    public void departmentForOuter() {
        String deptType = "TEL";
        UserModel userModel = new UserModel();

        List<Department> list = new ArrayList<>();
        Department department1 = new Department();
        department1.setId(1L);
        list.add(department1);


        when(departmentRepository.findAll(any(Predicate.class))).thenReturn(list);
        departmentService.departmentForOuter(deptType, userModel);

        departmentService.departmentForOuter("1", userModel);


    }

    @Test
    public void queryDepartmentsByOwner() {
        UserModel userModel = new UserModel();
        Set<Long> set = new HashSet<>();
        set.add(1L);
        userModel.setRoleIds(set);
        userModel.setUserName("123");
        userModel.setIsAdmin(1);
        List<Long> aresWorkOrderQARoleId = new ArrayList<>();
        aresWorkOrderQARoleId.add(2L);
        when(configs.getAresWorkOrderQARoleId()).thenReturn(aresWorkOrderQARoleId);

        List<Department> departments = new ArrayList<>();

        List<Department> list = new ArrayList<>();
        Department department1 = new Department();
        department1.setDeptCode("1");
        department1.setId(1L);
        list.add(department1);

        List<Long> deptIds = new ArrayList<>();
        deptIds.add(1L);
        userModel.setDeptIds(deptIds);
        when(departmentRepository.findAll(QDepartment.department.deptOwnerUserName.eq(userModel.getUserName()))).thenReturn(list);


        when(departmentRepository.findAll(QDepartment.department.id.in(deptIds))).thenReturn(list);

        when(departmentRepository.findAll(QDepartment.department.deptCode.like(department1.getDeptCode() + "%"))).thenReturn(null);

        userModel.setDeptId(1L);

        when(departmentRepository.findDepartmentById(userModel.getDeptId())).thenReturn(department1);
        departmentService.queryDepartmentsByOwner(userModel);
    }

    @Test
    public void queryDepartmentByIdList() {
        List<Long> deptIdList = new ArrayList<>();
        deptIdList.add(1L);

        when(departmentRepository.findAllById(deptIdList)).thenReturn(new ArrayList<>());
        departmentService.queryDepartmentByIdList(deptIdList);
    }


    @Test
    public void queryById() {
        Long deptId = 1L;

        when(departmentRepository.findById(deptId)).thenReturn(Optional.empty());
        departmentService.queryById(deptId);
    }

    @Test
    public void getParentDepartments() {
        Long deptId = 1L;
        List<Long> deptIdList = new ArrayList<>();
        deptIdList.add(2L);
        Integer deepCount = 1;

        Department department = new Department();
        Department parentDepartment = new Department();
        parentDepartment.setId(2L);
        department.setParent(parentDepartment);

        when(departmentRepository.findById(deptId)).thenReturn(Optional.of(department));

        when(departmentRepository.findById(2L)).thenReturn(Optional.of(department));


        departmentService.getParentDepartments(deptId, deptIdList, deepCount);
    }

    @Test
    public void getDepartmentNameByDeptId() {
        Long deptId = 1L;
        Department department = new Department();
        department.setDeptName("1");
        when(departmentRepository.findById(deptId)).thenReturn(Optional.of(department));
        departmentService.getDepartmentNameByDeptId(deptId);
    }


    @Test
    public void getSubDepartment() {
        UserModel userModel = new UserModel();

        when(userRoleDataAuthService.isDataAuthAll(userModel)).thenReturn(true);
        List<Map<String, String>> departmentMapList = new ArrayList<>();
        Map<String, String> map = new HashMap<>();
        map.put("id", "1");
        map.put("dept_type", "TEL");
        map.put("dept_status", "ENABLED");
        map.put("parent_id", "0");

        departmentMapList.add(map);
        when(departmentRepository.queryAllByLimit()).thenReturn(departmentMapList);


        PowerMockito.mockStatic(INameConvertEnumUtils.class);

        PowerMockito.when(INameConvertEnumUtils.convertToEnum(DepartmentType.class, "TEL")).thenReturn(DepartmentType.TEL);
        PowerMockito.when(INameConvertEnumUtils.convertToEnum(CommonState.class, "ENABLED")).thenReturn(CommonState.ENABLED);

        List<DepartmentVo> departmentVos = new ArrayList<>();
        DepartmentVo departmentVo = new DepartmentVo();
        departmentVo.setDeptType("TEL");
        departmentVos.add(departmentVo);
		PowerMockito.when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(departmentVos);
        departmentService.getSubDepartment(userModel);
    }


    @Test
    public void getSubDepartmentTwo() {
        UserModel userModel = new UserModel();
        userModel.setDeptId(1L);
        when(userRoleDataAuthService.isDataAuthAll(userModel)).thenReturn(false);

        when(userRoleDataAuthService.isDataAuthDepartment(userModel)).thenReturn(true);

        Set<Long> deptIdList = new HashSet<>();
        deptIdList.add(1L);
        when(userRoleDataAuthService.getCurrentAndSubDepartmentId(userModel)).thenReturn(deptIdList);
        List<Department> departments = new ArrayList<>();
        Department department = new Department();
        departments.add(department);
        when(departmentRepository.queryDepartmentsByIds(deptIdList)).thenReturn(departments);
		List<DepartmentVo> departmentVos = new ArrayList<>();
		PowerMockito.when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(departmentVos);
        departmentService.getSubDepartment(userModel);
    }

    @Test
    public void testQueryAllDepartmentVos() {
        // Setup
        final List<DepartmentVo> expectedResult = Arrays.asList(DepartmentVo.builder()
                .id(0L)
                .parentId(0L)
                .deptOwnerUserName("deptOwnerUserName")
                .build());

        // Configure SystemBasisFeignClient.queryAllDepartmentVos(...).
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.asList(DepartmentVo.builder()
                .id(0L)
                .parentId(0L)
                .deptOwnerUserName("deptOwnerUserName")
                .build()));

        // Run the test
        final List<DepartmentVo> result = departmentService.queryAllDepartmentVos();

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testQueryAllDepartmentVos_SystemBasisFeignClientReturnsNull() {
        // Setup
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(null);

        // Run the test
        final List<DepartmentVo> result = departmentService.queryAllDepartmentVos();

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testQueryAllDepartmentVos_SystemBasisFeignClientReturnsNoItems() {
        // Setup
        // Configure SystemBasisFeignClient.queryAllDepartmentVos(...).
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Collections.emptyList());

        // Run the test
        final List<DepartmentVo> result = departmentService.queryAllDepartmentVos();

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetOwnerDepartment() {
        // Setup
        final List<DepartmentVo> departmentVoList = Arrays.asList(DepartmentVo.builder()
                .id(0L)
                .parentId(0L)
                .deptOwnerUserName("deptOwnerUserName")
                .build());

        // Run the test
        departmentService.getOwnerDepartment(departmentVoList, "userName");
    }

    @Test
    public void testGetParentIdAndChildrenMap() {
        // Setup
        final List<DepartmentVo> departmentVoList = Arrays.asList(DepartmentVo.builder()
                .id(0L)
                .parentId(0L)
                .deptOwnerUserName("deptOwnerUserName")
                .build());
        // Run the test
        departmentService.getParentIdAndChildrenMap(departmentVoList);
    }

    @Test
    public void testGetCurrentAndChildDeptId1() {
        // Setup
        final Map<Long, List<Long>> parentIdAndChildrenMap = new HashMap<>();

        // Run the test
        final Set<Long> result = departmentService.getCurrentAndChildDeptId(parentIdAndChildrenMap, 0L);

        // Verify the results
        assertEquals(new HashSet<>(Arrays.asList(0L)), result);
    }

    @Test
    public void testGetCurrentAndChildDeptId2() {
        // Setup
        final Map<Long, List<Long>> parentIdAndChildrenMap = new HashMap<>();

        // Run the test
        departmentService.getCurrentAndChildDeptId(parentIdAndChildrenMap, 0L,
                new HashSet<>(Arrays.asList(0L)));
    }


//    @Test
//    public void testGetSubDepartment() throws Exception {
//        when(userRoleDataAuthService.isDataAuthAll(any(UserModel.class))).thenReturn(true);
//        when(userRoleDataAuthService.isDataAuthDepartment(any(UserModel.class))).thenReturn(true);
//        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));
//
//        List<SubDepartmentResponse> result = departmentService.getSubDepartment(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
//            put("ownTenants", "ownTenants");
//        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
//            put("config", "config");
//        }}))));
//        Assert.assertEquals(Arrays.<SubDepartmentResponse>asList(new SubDepartmentResponse()), result);
//    }

    @Test
    public void testGetCurrentAndSubDepartmentId() throws Exception {
        Set<Long> result = departmentService.getCurrentAndSubDepartmentId(new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))), Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));
    }

//    @Test
//    public void testGetCurrentDepartment() throws Exception {
//        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));
//
//        ResponseEntity<List<DepartmentVo>> result = departmentService.getCurrentDepartment("deptType", "collectionType", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
//            put("ownTenants", "ownTenants");
//        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
//            put("config", "config");
//        }}))));
//        Assert.assertEquals(new ResponseEntity<List<DepartmentVo>>(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")), null, HttpStatus.CONTINUE), result);
//    }

//    @Test
//    public void testGetCurrentAndChildDeptId() throws Exception {
//        Set<Long> result = departmentService.getCurrentAndChildDeptId(new HashMap<Long, List<Long>>() {{
//            put(Long.valueOf(1), Arrays.<Long>asList(Long.valueOf(1)));
//        }}, Long.valueOf(1));
//        Assert.assertEquals(new HashSet<Long>(Arrays.asList(Long.valueOf(1))), result);
//    }

    @Test
    public void testGetLeavesDeptIdList() throws Exception {
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));

        List<Long> result = departmentService.getLeavesDeptIdList(Arrays.<Long>asList(Long.valueOf(1)));
    }

    @Test
    public void testGetDeptIdParentIdMap() throws Exception {
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));

        Map<Long, Long> result = departmentService.getDeptIdParentIdMap();
        Assert.assertEquals(new HashMap<Long, Long>() {{
            put(Long.valueOf(1), Long.valueOf(1));
        }}, result);
    }

    @Test(expected = CjjClientException.class)
    public void testGetCurrentDepartment() throws Exception {
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));

        ResponseEntity<List<DepartmentVo>> result = departmentService.getCurrentDepartment("deptType", "collectionType", new UserModel("userName", "realName", Long.valueOf(1), "token", "companyCode", new HashSet<Long>(Arrays.asList(Long.valueOf(1))), Long.valueOf(1), "deptName", "deptCode", "avatar", DepartmentType.WAIT_DISTRIBUTE, "principalName", Long.valueOf(1), "deptNo", "userCode", "handCode", Integer.valueOf(0), CommonState.ENABLED, "ticket", "agentId", "agentExt", SwitchState.OPEN, Integer.valueOf(0), "passwordOverdueDay", Integer.valueOf(0), "uid", Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Arrays.<Long>asList(Long.valueOf(1)), Boolean.TRUE, new CallAssistInfo("assistToken", true, true, true, true, "message"), CallAssistType.SYNC_ASSIST, "selectTenantCode", Arrays.<Map<String, String>>asList(new HashMap<String, String>() {{
            put("ownTenants", "ownTenants");
        }}), "dataAuth", "workPhoneNumber", Integer.valueOf(1), "13800138000", "13900139000", "13800138000", "agentType", new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<String, String>() {{
            put("config", "config");
        }}))));
        Assert.assertEquals(new ResponseEntity<List<DepartmentVo>>(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")), null, HttpStatus.CONTINUE), result);
    }
}
