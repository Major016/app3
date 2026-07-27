package cn.fintecher.fplms.service.service.node;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.MobileAccountRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.yomahub.liteflow.core.NodeComponent;
import com.yomahub.liteflow.entity.executor.NodeExecutor;
import com.yomahub.liteflow.entity.flow.Executable;
import com.yomahub.liteflow.enums.NodeTypeEnum;
import com.yomahub.liteflow.monitor.MonitorBus;
import com.yomahub.liteflow.property.LiteflowConfig;
import org.apache.poi.ss.formula.functions.T;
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
public class WorkCallInMobileFilterNodeCondTest {
    @Mock
    Configs configs;
    @Mock
    MobileAccountRepository mobileAccountRepository;
    @Mock
    UserRepository userRepository;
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
    WorkCallInMobileFilterNodeCond workCallInMobileFilterNodeCond;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    @Test
    public void testGetMobileUserInfo() throws Exception {
        when(mobileAccountRepository.findUserNameByDeviceId(anyString())).thenReturn("findUserNameByDeviceIdResponse");
        when(userRepository.findByUserName(anyString())).thenReturn(Arrays.<User>asList(new User()));

        User result = workCallInMobileFilterNodeCond.getMobileUserInfo("deviceId");
        Assert.assertEquals(new User(), result);
    }

    @Test
    public void testIsAccess() throws Exception {
        boolean result = workCallInMobileFilterNodeCond.isAccess();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testIsContinueOnError() throws Exception {
        boolean result = workCallInMobileFilterNodeCond.isContinueOnError();
    }

    @Test
    public void testIsEnd() throws Exception {
        boolean result = workCallInMobileFilterNodeCond.isEnd();
    }

    @Test
    public void testSetIsEnd() throws Exception {
        workCallInMobileFilterNodeCond.setIsEnd(true);
    }

    @Test
    public void testRemoveIsEnd() throws Exception {
        workCallInMobileFilterNodeCond.removeIsEnd();
    }

    @Test
    public void testSetSlotIndex() throws Exception {
        NodeComponent result = workCallInMobileFilterNodeCond.setSlotIndex(Integer.valueOf(0));
    }

    @Test
    public void testGetSlotIndex() throws Exception {
        Integer result = workCallInMobileFilterNodeCond.getSlotIndex();
    }

    @Test
    public void testRemoveSlotIndex() throws Exception {
        workCallInMobileFilterNodeCond.removeSlotIndex();
    }

    @Test
    public void testGetNodeId() throws Exception {
        String result = workCallInMobileFilterNodeCond.getNodeId();
    }

    @Test
    public void testSetNodeId() throws Exception {
        workCallInMobileFilterNodeCond.setNodeId("nodeId");
    }

    @Test
    public void testGetSelf() throws Exception {
        NodeComponent result = workCallInMobileFilterNodeCond.getSelf();
    }

    @Test
    public void testSetSelf() throws Exception {
        workCallInMobileFilterNodeCond.setSelf(new WorkCallInNoticeNode());
    }

    @Test
    public void testGetName() throws Exception {
        String result = workCallInMobileFilterNodeCond.getName();
    }

    @Test
    public void testSetName() throws Exception {
        workCallInMobileFilterNodeCond.setName("name");
    }

    @Test
    public void testGetType() throws Exception {
        NodeTypeEnum result = workCallInMobileFilterNodeCond.getType();
    }

    @Test
    public void testSetType() throws Exception {
        workCallInMobileFilterNodeCond.setType(NodeTypeEnum.COMMON);
    }

    @Test
    public void testGetRetryCount() throws Exception {
        int result = workCallInMobileFilterNodeCond.getRetryCount();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetRetryCount() throws Exception {
        workCallInMobileFilterNodeCond.setRetryCount(0);
    }

    @Test
    public void testGetNodeExecutorClass() throws Exception {
        Class<? extends NodeExecutor> result = workCallInMobileFilterNodeCond.getNodeExecutorClass();
    }

    @Test
    public void testSetNodeExecutorClass() throws Exception {
        workCallInMobileFilterNodeCond.setNodeExecutorClass(null);
    }

    @Test
    public void testSetTag() throws Exception {
        workCallInMobileFilterNodeCond.setTag("tag");
    }

    @Test
    public void testGetTag() throws Exception {
        String result = workCallInMobileFilterNodeCond.getTag();
    }

    @Test
    public void testSetCondNodeMap() throws Exception {
        workCallInMobileFilterNodeCond.setCondNodeMap(new HashMap<String, Executable>() {{
            put("condNodeMap", null);
        }});
    }

    @Test
    public void testGetMonitorBus() throws Exception {
        MonitorBus result = workCallInMobileFilterNodeCond.getMonitorBus();
    }

    @Test
    public void testSetMonitorBus() throws Exception {
        workCallInMobileFilterNodeCond.setMonitorBus(new MonitorBus(new LiteflowConfig()));
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme