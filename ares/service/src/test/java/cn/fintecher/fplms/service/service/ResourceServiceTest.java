package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.QResource;
import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.ResourceCreateRequest;
import cn.fintecher.fplms.service.model.request.ResourceModelRequestBase;
import cn.fintecher.fplms.service.model.response.ResourceModelResponse;
import cn.fintecher.fplms.service.repository.ResourceRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import cn.fintecher.fplms.service.repository.RoleRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;

import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@SpringBootTest
public class ResourceServiceTest {
	@InjectMocks
	private ResourceService resourceService;

	@Mock
	private ResourceRepository resourceRepository;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	private ModelMapper modelMapper;

	@Mock
	private RedisTemplate<String, Object> jacksonObjectRedisTemplate;


	@Mock
	private Configs configs;

	@Test
	public void getResourceAll() {
		List<Resource> resourceList = new ArrayList<>();
		Resource resource = new Resource();
		resource.setParent(1L);

		when(resourceRepository.findAll()).thenReturn(resourceList);

		resourceService.getResourceAll();
	}

	@Test
	public void getResourceAllPage() {
		UserModel userModel = new UserModel();
		Pageable pageable= PageRequest.of(0, 5);
		ResourceModelRequestBase resourceModelRequest = new ResourceModelRequestBase();
		List<Resource> list = new ArrayList<>();
		Resource resource = new Resource();
		resource.setParent(1L);
		list.add(resource);
		Page<Resource> resourcePage = new PageImpl<>(list, pageable, 1L);
		when(resourceRepository.findAll(any(BooleanBuilder.class), any(Pageable.class))).thenReturn(resourcePage);

//		when(resourceRepository.getOne(1L)).thenReturn(resource);


		resourceService.getResourceAllPage(userModel,pageable,resourceModelRequest);
	}

	@Test
	public void createResource() {
		UserModel userModel= new UserModel();
		ResourceCreateRequest resourceModelRequest=new ResourceCreateRequest();
		resourceModelRequest.setParentId(1L);

		Set<Long> roleIds = new HashSet<>();
		roleIds.add(1L);

		userModel.setRoleIds(roleIds);
		Role role = new Role();
		Set<Resource> resources = new HashSet<>();
		role.setResources(resources);
		when(roleRepository.getOne(1L)).thenReturn(role);
		ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

		when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

		when(configs.getIsVerticalAuthSwitch()).thenReturn(0);

		List<Resource> list = new ArrayList<>();
		Resource resource = new Resource();
		list.add(resource);
//		when(resourceRepository.getIsAuthenticationAllByResource("Y")).thenReturn(list);
		resourceService.createResource(userModel,resourceModelRequest);
	}


	@Test
	public void deleteResourceById(){
		UserModel userModel= new UserModel();
		Set<Long> roleIds = new HashSet<>();
		roleIds.add(1L);
		userModel.setRoleIds(roleIds);
		Long id=1L;
		List<Resource> list = new ArrayList<>();
		Resource resource = new Resource();
		resource.setId(1L);
		list.add(resource);

		when(resourceRepository.findAll(QResource.resource.parent.eq(id))).thenReturn(list);

		List<Role> roleList = new ArrayList<>();
		Role role = new Role();
		role.setId(1L);
		Set<Resource> set = new HashSet<>();
		role.setResources(set);
		roleList.add(role);
		when(roleRepository.findAll()).thenReturn(roleList);


		when(roleRepository.getOne(anyLong())).thenReturn(role);

		ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

		when(jacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);

		resourceService.deleteResourceById(userModel,id);

	}
}
