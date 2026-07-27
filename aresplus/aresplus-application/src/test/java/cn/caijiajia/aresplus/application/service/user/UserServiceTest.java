package cn.caijiajia.aresplus.application.service.user;

import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.repository.user.UserFieldRepository;
import cn.caijiajia.aresplus.application.converter.user.UserConverter;
import cn.caijiajia.aresplus.application.utils.Md5;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.req.system.UserModifyRequest;
import cn.caijiajia.aresplus.dto.req.system.UserRequest;
import cn.caijiajia.aresplus.dto.req.user.UsersByCompanyCodeReq;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.user.UsersByCompanyCodeResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCompanyDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceCompanyMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserPasswordLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCompany;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserField;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Test
    public void testUpdateUserPasswordRejectsIdenticalPassword() {
        UserService service = new UserService();
        UserModifyRequest request = new UserModifyRequest();
        request.setUserId(1L);
        request.setOldPassword("same");
        request.setNewPassword("same");

        try {
            service.updateUserPassword(request);
            Assert.fail("expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertTrue(e.getMessage().contains("密码"));
        }
    }

    @Test
    public void testUpdateUserPasswordRejectsRecentPasswordReuse() {
        UserService service = new UserService();
        UserRepository userRepository = mock(UserRepository.class);
        PlcUserPasswordLogMapper passwordLogMapper = mock(PlcUserPasswordLogMapper.class);
        ReflectionTestUtils.setField(service, "userRepository", userRepository);
        ReflectionTestUtils.setField(service, "plcUserPasswordLogMapper", passwordLogMapper);

        UserModifyRequest request = new UserModifyRequest();
        request.setUserId(1L);
        request.setOldPassword("old");
        request.setNewPassword("new");

        PlcUser user = new PlcUser();
        user.setId(1L);
        user.setPassword(Md5.encrypt("old"));
        when(userRepository.findById(1L)).thenReturn(user);
        when(passwordLogMapper.selectLastPasswordByUserId(1L)).thenReturn(Collections.singletonList(Md5.encrypt("new")));

        try {
            service.updateUserPassword(request);
            Assert.fail("expected CjjClientException");
        } catch (CjjClientException e) {
            Assert.assertTrue(e.getMessage().contains("最近"));
        }
    }

    @Test
    public void testGetPasswordOverdueDayReturnsZeroWhenUsingDefaultPassword() {
        UserService service = new UserService();
        UserRepository userRepository = mock(UserRepository.class);
        SystemParamRepository systemParamRepository = mock(SystemParamRepository.class);
        ReflectionTestUtils.setField(service, "userRepository", userRepository);
        ReflectionTestUtils.setField(service, "systemParamRepository", systemParamRepository);

        UserRequest request = new UserRequest();
        request.setUserId(1L);

        when(systemParamRepository.findParamValueByParamCode(Constants.SYS_PARAM_DEFAULT_PASSWORD)).thenReturn("123456");
        PlcUser user = new PlcUser();
        user.setId(1L);
        user.setPassword(Md5.encrypt(Md5.encrypt("123456")));
        when(userRepository.findById(1L)).thenReturn(user);

        CommonResult<?> result = service.getPasswordOverdueDay(request);

        Assert.assertEquals(Integer.valueOf(0), result.getData());
    }

    @Test
    public void testGetPasswordOverdueDayReturnsZeroWhenPasswordLogMissing() {
        UserService service = new UserService();
        UserRepository userRepository = mock(UserRepository.class);
        SystemParamRepository systemParamRepository = mock(SystemParamRepository.class);
        PlcUserPasswordLogMapper passwordLogMapper = mock(PlcUserPasswordLogMapper.class);
        ReflectionTestUtils.setField(service, "userRepository", userRepository);
        ReflectionTestUtils.setField(service, "systemParamRepository", systemParamRepository);
        ReflectionTestUtils.setField(service, "plcUserPasswordLogMapper", passwordLogMapper);

        UserRequest request = new UserRequest();
        request.setUserId(2L);

        PlcUser user = new PlcUser();
        user.setId(2L);
        user.setPassword("custom-password");
        when(userRepository.findById(2L)).thenReturn(user);
        when(systemParamRepository.findParamValueByParamCode(Constants.SYS_PARAM_DEFAULT_PASSWORD)).thenReturn("123456");
        when(passwordLogMapper.findLastUpdateTime(2L)).thenReturn(null);

        CommonResult<?> result = service.getPasswordOverdueDay(request);

        Assert.assertEquals(Integer.valueOf(0), result.getData());
    }

    @Test
    public void testGetUsersByCompanyCodeReturnsEmptyWhenNoEligibleUser() {
        UserService service = new UserService();
        PlcOutSourceCompanyMapper plcOutSourceCompanyMapper = mock(PlcOutSourceCompanyMapper.class);
        PlcCompanyDepartmentMapper plcCompanyDepartmentMapper = mock(PlcCompanyDepartmentMapper.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        ReflectionTestUtils.setField(service, "plcOutSourceCompanyMapper", plcOutSourceCompanyMapper);
        ReflectionTestUtils.setField(service, "plcCompanyDepartmentMapper", plcCompanyDepartmentMapper);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);

        PlcOutSourceCompany company = new PlcOutSourceCompany();
        company.setId(99L);
        when(plcOutSourceCompanyMapper.findbyCompanyCode("COMPANY-1")).thenReturn(company);
        when(plcCompanyDepartmentMapper.selectDeptIdByCompanyId(99L)).thenReturn(Arrays.asList(11L, 22L));
        when(plcUserMapper.findAllByConditionHints(any(), any())).thenReturn(Collections.emptyList());

        UsersByCompanyCodeReq req = new UsersByCompanyCodeReq();
        req.setCompanyCode("COMPANY-1");
        req.setPage(1);
        req.setSize(10);

        PageResponse<?> response = service.getUsersByCompanyCode(req);

        Assert.assertNotNull(response);
        Assert.assertTrue(response.getContent().isEmpty());
        Assert.assertEquals(Long.valueOf(0L), response.getTotalElements());
        Assert.assertEquals(Integer.valueOf(0), response.getTotalPages());
    }

    @Test
    public void testGetUsersByCompanyCodeBuildsResponseWhenUserExists() {
        UserService service = new UserService();
        PlcOutSourceCompanyMapper plcOutSourceCompanyMapper = mock(PlcOutSourceCompanyMapper.class);
        PlcCompanyDepartmentMapper plcCompanyDepartmentMapper = mock(PlcCompanyDepartmentMapper.class);
        PlcUserMapper plcUserMapper = mock(PlcUserMapper.class);
        UserConverter userConverter = mock(UserConverter.class);
        ConstantConfigRepository constantConfigRepository = mock(ConstantConfigRepository.class);
        UserFieldRepository userFieldRepository = mock(UserFieldRepository.class);
        ReflectionTestUtils.setField(service, "plcOutSourceCompanyMapper", plcOutSourceCompanyMapper);
        ReflectionTestUtils.setField(service, "plcCompanyDepartmentMapper", plcCompanyDepartmentMapper);
        ReflectionTestUtils.setField(service, "plcUserMapper", plcUserMapper);
        ReflectionTestUtils.setField(service, "userConverter", userConverter);
        ReflectionTestUtils.setField(service, "constantConfigRepository", constantConfigRepository);
        ReflectionTestUtils.setField(service, "userFieldRepository", userFieldRepository);

        PlcOutSourceCompany company = new PlcOutSourceCompany();
        company.setId(100L);
        when(plcOutSourceCompanyMapper.findbyCompanyCode("COMPANY-2")).thenReturn(company);
        when(plcCompanyDepartmentMapper.selectDeptIdByCompanyId(100L)).thenReturn(Collections.singletonList(88L));

        PlcUser plcUser = new PlcUser();
        plcUser.setId(7L);
        when(plcUserMapper.findAllByConditionHints(any(), any())).thenReturn(Collections.singletonList(plcUser));
        when(constantConfigRepository.queryConstantByParamCache(Constants.MODULE_FILED_CODE, null)).thenReturn(Collections.emptyList());
        when(userFieldRepository.findByUserIdAndFieldCode(Collections.singletonList(7L), Collections.singletonList(Constants.MODULE_FILED_CODE)))
                .thenReturn(Collections.singletonList(new PlcUserField()));

        UsersByCompanyCodeResp resp = new UsersByCompanyCodeResp();
        resp.setId(7L);
        when(userConverter.toUsersByCompanyCodeResp(plcUser)).thenReturn(resp);

        UsersByCompanyCodeReq req = new UsersByCompanyCodeReq();
        req.setCompanyCode("COMPANY-2");
        req.setPage(1);
        req.setSize(10);

        PageResponse<UsersByCompanyCodeResp> response = service.getUsersByCompanyCode(req);

        Assert.assertEquals(1, response.getContent().size());
        Assert.assertEquals(Long.valueOf(7L), response.getContent().get(0).getId());
    }
}
