package cn.fintecher.fplms.service.auth;

import cn.fintecher.fplms.common.enums.ResourceType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class UserAuthComponentTest {

    @Mock
    private AuthRedisComponent authRedisComponent;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserAuthComponent userAuthComponent;

    private UserAuth userAuth;
    private UserModel userModel;
    private Set<Long> resourceIdSet;
    private String CACHE_USER_PREFIX = "ares.hor.auth.user.res-";

    private User user;
    private Department department;

    @Before
    public void setUp() {
        department = new Department();
        department.setId(1L);

        user = new User();
        user.setId(1L);
        user.setDepartment(department);

        resourceIdSet = new HashSet<>();
        resourceIdSet.add(1L);

        userAuth = new UserAuth();
        userAuth.setResourceIdSet(resourceIdSet);

        userModel = new UserModel();
        userModel.setUserId(1L);
        Set<Long> roleIdSet = new HashSet<>(1);
        roleIdSet.add(1L);
        userModel.setRoleIds(roleIdSet);
    }

    @Test
    public void testSaveUserAuthToRedisWhenCalledThenSaveDataToRedis() {
        // Arrange
        String key = CACHE_USER_PREFIX + userModel.getUserId();
        String value = JSON.toJSONString(userAuth.getResourceIdSet());

        // Act
        userAuthComponent.saveUserAuthToRedis(userAuth, userModel);

        // Assert
        verify(authRedisComponent).setDataToRedis(key, value);
    }

    @Test
    public void testFindUserAuthWhenUserAuthExistsInRedis() {
        // Arrange
        Resource resource1 = new Resource();
        resource1.setId(12101L);
        resource1.setType(ResourceType.MENU);
        Resource resource2 = new Resource();
        resource2.setId(12104L);
        resource2.setType(ResourceType.MENU);
        Set<Resource> resourceHashSet = new HashSet<>();
        resourceHashSet.add(resource1);
        resourceHashSet.add(resource2);

        Role role = new Role();
        role.setResources(resourceHashSet);
//        Mockito.when(roleRepository.findById(any(Long.class))).thenReturn(Optional.of(role));

        Mockito.when(authRedisComponent.hasKey(CACHE_USER_PREFIX + userModel.getUserId())).thenReturn(true);

        Mockito.when(authRedisComponent.getValue(CACHE_USER_PREFIX + userModel.getUserId())).thenReturn(JSONObject.toJSONString(resourceHashSet));

        // Act
        UserAuth result = userAuthComponent.findUserAuth(userModel);


        // Assert
        assertNotEquals(userAuth, result);
    }

    @Test
    public void testFindUserAuthWhenUserAuthDoesNotExistInRedis() {
        Resource resource = new Resource();
        resource.setId(12101L);
        resource.setType(ResourceType.MENU);
        Set<Resource> resourceHashSet = new HashSet<>();
        resourceHashSet.add(resource);

        Role role = new Role();
        role.setResources(resourceHashSet);
        Mockito.when(roleRepository.findById(any(Long.class))).thenReturn(Optional.of(role));

        // Act
        UserAuth result = userAuthComponent.findUserAuth(userModel);

        // Assert
        assertNotEquals(userAuth, result);
    }

    @Test
    public void testFindUserDeptWhenUserNotPresentThenReturnNull() {
        // Arrange
        // Act
        Department result = userAuthComponent.findUserDept(user.getId());

        // Assert
        assertNull(result);
    }

    @Test
    public void testSaveUserAuthToRedis() {
        // Arrange
        // Act
        UserAuth result = userAuthComponent.saveUserAuthToRedis(userModel);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testSaveUserAuthToRedis2() {
        // Arrange
        Resource resource1 = new Resource();
        resource1.setId(12101L);
        resource1.setType(ResourceType.MENU);
        Resource resource2 = new Resource();
        resource2.setId(12104L);
        resource2.setType(ResourceType.MENU);
        Set<Resource> resourceHashSet = new HashSet<>();
        resourceHashSet.add(resource1);
        resourceHashSet.add(resource2);

        Role role = new Role();
        role.setResources(resourceHashSet);
        Set<Role> roleSet = new HashSet<>();
        roleSet.add(role);

        // Act
        userAuthComponent.saveUserAuthToRedis(1L, roleSet);

        // Assert
    }

    @Test
    public void testDelUserResource() {
        // Arrange
        long userId = 1L;
        // Act
        userAuthComponent.delUserResource(userId);

        // Assert
        verify(authRedisComponent, times(1)).deleteKey(CACHE_USER_PREFIX + userId);
    }
}