package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccountQueryInfo;
import cn.fintecher.fplms.service.model.request.CloudMobileAccountListRequest;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountLogRepository;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.redisson.RedissonRedLock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

/**
 * @author
 */
public class CloudMobileAccountServiceTest {
    @Mock
    DistributedLock distributedLock;
    @Mock
    PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;
    @Mock
    PlcCloudMobileAccountLogRepository plcCloudMobileAccountLogRepository;
    @Mock
    SystemBasisFeignClient systemBasisFeignClient;
    @Mock
    RedissonRedLock redissonRedLock;
    @InjectMocks
    CloudMobileAccountService cloudMobileAccountService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testAddCloudMobileAccount() throws Exception {
        when(distributedLock.lock(anyString())).thenReturn(redissonRedLock);
        when(plcCloudMobileAccountRepository.selectByCloudMobileAccount(anyString(), anyInt())).thenReturn(null);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        cloudMobileAccountService.addCloudMobileAccount("staffUserName", "mobileAccount", "operatorName");
    }

    @Test
    public void testRemoveCloudMobileAccount() throws Exception {
        when(distributedLock.lock(anyString())).thenReturn(redissonRedLock);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        cloudMobileAccountService.removeCloudMobileAccount("staffUserName", "operator");
    }

    @Test
    public void testRemove() throws Exception {
        when(distributedLock.lock(anyString())).thenReturn(redissonRedLock);
        when(plcCloudMobileAccountRepository.selectByStaffUserName(anyString(), anyInt())).thenReturn(null);

        cloudMobileAccountService.remove("staffUserName", "operator");
    }

    @Test
    public void testListCloudMobileAccount() throws Exception {
        when(systemBasisFeignClient.queryAllDepartmentVos()).thenReturn(Arrays.<DepartmentVo>asList(new DepartmentVo(Long.valueOf(1), "deptCode", "deptName", "deptType", Long.valueOf(1), "deptOwnerUserName", "description")));
        Page<Map<String, Object>> pageInfos = new PageImpl<>(Arrays.<Map<String, Object>>asList(new HashMap<String, Object>()));
        when(plcCloudMobileAccountRepository.findUserWithCloudMobileAccount(any(), any(), any(), any())).thenReturn(pageInfos);

        Page<PlcCloudMobileAccountQueryInfo> result = cloudMobileAccountService.listCloudMobileAccount(new CloudMobileAccountListRequest(), null);
    }
}