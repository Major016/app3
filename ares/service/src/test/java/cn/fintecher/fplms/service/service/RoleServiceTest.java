package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.model.RoleModel;
import cn.fintecher.fplms.service.model.request.AddUserRoleRequest;
import cn.fintecher.fplms.service.model.response.ResourceResponse;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserRoleRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class RoleServiceTest {
	@InjectMocks
	private RoleService roleService;

	@Mock
	private ResourceService resourceService;

	@Mock
	private TenantService tenantService;

	@Mock
	private ConstantConfigService constantConfigService;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	private ModelMapper modelMapper;

	@Mock
	private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

	@Mock
	private UserRoleRepository userRoleRepository;

	@Mock
	private UserRepository userRepository;


	@Test
	public void refreshRoleResourceCache() {
		List<Role> roleRepositoryAll =new ArrayList<>();
		Role role = new Role();
		role.setId(1L);
		Set<Resource> resources = new HashSet<>();
		role.setResources(resources);
		roleRepositoryAll.add(role);

		when(roleRepository.findAll()).thenReturn(roleRepositoryAll);

		ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

		when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
		Type resourceType = new TypeToken<Set<ResourceResponse>>() {
		}.getType();

		RoleModel roleModel = new RoleModel();
		roleModel.setId(1L);
		when(modelMapper.map(role, RoleModel.class)).thenReturn(roleModel);


		Set<ResourceResponse> resourceResponses = new HashSet<>();

		when(modelMapper.map(role.getResources(), resourceType)).thenReturn(resourceResponses);


		roleService.refreshRoleResourceCache();
	}

	@Test
	public void addUserRole(){
		AddUserRoleRequest req = new AddUserRoleRequest();
		List<Long> userIds = Arrays.asList(1L);
		req.setUserIds(userIds);
		req.setRoleId(1L);

		when(userRoleRepository.exists(QUserRole.userRole.userId.eq(1L).and(QUserRole.userRole.roleId.eq(1L)))).thenReturn(true);

		roleService.addUserRole(req);
	}

	@Test
	public void getUserResource(){
		Long userId=1L;
		int ov=1;

		List<Long> userRoleList = Arrays.asList(1L);
		when(userRoleRepository.getUserIdAndRoleList(1L)).thenReturn(userRoleList);

		List<Resource> lsitResource = new ArrayList<>();
		Resource resource = new Resource();
		resource.setDependencies("1");
		lsitResource.add(resource);
		Set<Long> roleIds = new HashSet<>();
		roleIds.add(1L);
		when(resourceService.getAllByResource("Y", new ArrayList<>(roleIds))).thenReturn(lsitResource);

		when(resourceService.getDependenciesByResource("Y", userRoleList)).thenReturn(lsitResource);

		ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

		when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

		roleService.getUserResource(userId,ov);
	}


	@Test
	public void getUserResourceTwo(){
		Long userId=1L;
		int ov=1;

		List<Long> userRoleList = Arrays.asList(1L);
		when(userRoleRepository.getUserIdAndRoleList(1L)).thenReturn(userRoleList);

		List<Resource> lsitResource = new ArrayList<>();
		Resource resource = new Resource();
		resource.setDependencies("");
		lsitResource.add(resource);
		Set<Long> roleIds = new HashSet<>();
		roleIds.add(1L);
		when(resourceService.getAllByResource("Y", new ArrayList<>(roleIds))).thenReturn(lsitResource);

//		when(resourceService.getDependenciesByResource("Y", userRoleList)).thenReturn(lsitResource);

		ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

		when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

		roleService.getUserResource(userId,ov);
	}

	@Test
	public void checkLastRole(){
		List<Long> userIds=Arrays.asList(1L);
		long roleId=1L;

		List<User> users = new ArrayList();
		User user = new User();
		user.setId(1L);
		users.add(user);
		when(userRepository.findAll(QUser.user.id.in(userIds).and(QUser.user.roles.any().id.ne(roleId)))).thenReturn(users);


		roleService.checkLastRole(userIds,roleId);
	}
}
