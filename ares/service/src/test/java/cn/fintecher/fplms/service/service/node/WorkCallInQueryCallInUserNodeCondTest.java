package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.repository.*;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.yomahub.liteflow.core.NodeComponent;
import com.yomahub.liteflow.entity.executor.NodeExecutor;
import com.yomahub.liteflow.entity.flow.Executable;
import com.yomahub.liteflow.enums.NodeTypeEnum;
import com.yomahub.liteflow.monitor.MonitorBus;
import com.yomahub.liteflow.property.LiteflowConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class WorkCallInQueryCallInUserNodeCondTest {
    @Mock
    PlcCallRecordReposittory plcCallRecordReposittory;
    @Mock
    SmsRecordRepository smsRecordRepository;
    @Mock
    PersonalContactRepository personalContactRepository;
    @Mock
    MobileAccountRepository mobileAccountRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    CaseInfoRecordRepository caseInfoRecordRepository;
    @Mock
    CaseInfoRepository caseInfoRepository;
    @Mock
    Logger LOG;
    @Mock
    TransmittableThreadLocal<Integer> slotIndexTL;
    @Mock
    MonitorBus monitorBus;
    @Mock
    TransmittableThreadLocal<String> tagTL;
    @Mock
    TransmittableThreadLocal<Map<String, Executable>> condNodeMapTL;
    //Field type of type NodeTypeEnum - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set
    @Mock
    NodeComponent self;
    //Field retryForExceptions of type Class - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set
    //Field nodeExecutorClass of type Class - was not mocked since Mockito doesn't mock a Final class when 'mock-maker-inline' option is not set
    @Mock
    TransmittableThreadLocal<Boolean> isEndTL;
    @InjectMocks
    WorkCallInQueryCallInUserNodeCond workCallInQueryCallInUserNodeCond;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetMobileUserInfo() throws Exception {
        when(mobileAccountRepository.findUserNameByDeviceId(anyString())).thenReturn("findUserNameByDeviceIdResponse");
        when(userRepository.findByUserName(anyString())).thenReturn(Arrays.<User>asList(new User()));

        User result = workCallInQueryCallInUserNodeCond.getMobileUserInfo("deviceId");
        Assert.assertEquals(new User(), result);
    }

    @Test
    public void testIsAccess() throws Exception {
        boolean result = workCallInQueryCallInUserNodeCond.isAccess();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testIsContinueOnError() throws Exception {
        boolean result = workCallInQueryCallInUserNodeCond.isContinueOnError();
    }

    @Test
    public void testIsEnd() throws Exception {
        boolean result = workCallInQueryCallInUserNodeCond.isEnd();
    }

    @Test
    public void testSetIsEnd() throws Exception {
        workCallInQueryCallInUserNodeCond.setIsEnd(true);
    }

    @Test
    public void testRemoveIsEnd() throws Exception {
        workCallInQueryCallInUserNodeCond.removeIsEnd();
    }

    @Test
    public void testSetSlotIndex() throws Exception {
        NodeComponent result = workCallInQueryCallInUserNodeCond.setSlotIndex(Integer.valueOf(0));
    }

    @Test
    public void testGetSlotIndex() throws Exception {
        Integer result = workCallInQueryCallInUserNodeCond.getSlotIndex();
    }

    @Test
    public void testRemoveSlotIndex() throws Exception {
        workCallInQueryCallInUserNodeCond.removeSlotIndex();
    }

    @Test
    public void testGetNodeId() throws Exception {
        String result = workCallInQueryCallInUserNodeCond.getNodeId();
    }

    @Test
    public void testSetNodeId() throws Exception {
        workCallInQueryCallInUserNodeCond.setNodeId("nodeId");
    }

    @Test
    public void testGetSelf() throws Exception {
        NodeComponent result = workCallInQueryCallInUserNodeCond.getSelf();
    }

    @Test
    public void testSetSelf() throws Exception {
        workCallInQueryCallInUserNodeCond.setSelf(new WorkCallInNoticeNode());
    }

    @Test
    public void testGetName() throws Exception {
        String result = workCallInQueryCallInUserNodeCond.getName();
    }

    @Test
    public void testSetName() throws Exception {
        workCallInQueryCallInUserNodeCond.setName("name");
    }

    @Test
    public void testGetType() throws Exception {
        NodeTypeEnum result = workCallInQueryCallInUserNodeCond.getType();
    }

    @Test
    public void testSetType() throws Exception {
        workCallInQueryCallInUserNodeCond.setType(NodeTypeEnum.COMMON);
    }

    @Test
    public void testGetRetryCount() throws Exception {
        int result = workCallInQueryCallInUserNodeCond.getRetryCount();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetRetryCount() throws Exception {
        workCallInQueryCallInUserNodeCond.setRetryCount(0);
    }

    @Test
    public void testGetNodeExecutorClass() throws Exception {
        Class<? extends NodeExecutor> result = workCallInQueryCallInUserNodeCond.getNodeExecutorClass();
    }

    @Test
    public void testSetNodeExecutorClass() throws Exception {
        workCallInQueryCallInUserNodeCond.setNodeExecutorClass(null);
    }

    @Test
    public void testSetTag() throws Exception {
        workCallInQueryCallInUserNodeCond.setTag("tag");
    }

    @Test
    public void testGetTag() throws Exception {
        String result = workCallInQueryCallInUserNodeCond.getTag();
    }

    @Test
    public void testSetCondNodeMap() throws Exception {
        workCallInQueryCallInUserNodeCond.setCondNodeMap(new HashMap<String, Executable>() {{
            put("condNodeMap", null);
        }});
    }

    @Test
    public void testGetMonitorBus() throws Exception {
        MonitorBus result = workCallInQueryCallInUserNodeCond.getMonitorBus();
    }

    @Test
    public void testSetMonitorBus() throws Exception {
        workCallInQueryCallInUserNodeCond.setMonitorBus(new MonitorBus(new LiteflowConfig()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme