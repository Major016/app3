package cn.caijiajia.textengine.chat.graph.admin.job;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.SamplingConfigType;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * DryRunExpireJob 单元测试。
 * <p>
 * 测试范围：空跑到期检查、过期版本处理、异常处理。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
@RunWith(MockitoJUnitRunner.class)
public class DryRunExpireJobTest {

    private static final String TENANT_CODE = "test_tenant";
    private static final String FLOW_CODE = "vasRefundFlow";

    @Mock
    private FlowVersionRepository flowVersionRepository;

    @Mock
    private FlowRepository flowRepository;

    @Mock
    private FlowVersionLogService flowVersionLogService;

    @InjectMocks
    private DryRunExpireJob dryRunExpireJob;

    private Flow flow;
    private FlowVersion expiredVersion;

    @Before
    public void setUp() {
        flow = Flow.builder()
                .id(1L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode())
                .build();

        expiredVersion = FlowVersion.builder()
                .id(1L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(1)
                .status(FlowVersionStatus.DRY_RUN.getCode())
                .build();
    }

    /**
     * 测试空跑到期检查 - 无过期版本。
     */
    @Test
    public void testCheckExpiredDryRuns_NoExpiredVersions() {
        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(Collections.emptyList());

        dryRunExpireJob.checkExpiredDryRuns();

        verify(flowVersionRepository).findExpiredDryRunVersions(any(Date.class));
        verify(flowRepository, never()).findByFlowCode(any());
        verify(flowVersionRepository, never()).updateVersion(any());
    }

    /**
     * 测试空跑到期检查 - 有过期版本，处理成功。
     */
    @Test
    public void testCheckExpiredDryRuns_HasExpiredVersion_Success() {
        List<FlowVersion> expiredVersions = Collections.singletonList(expiredVersion);

        FlowSamplingConfig samplingConfig = FlowSamplingConfig.builder()
                .id(1L)
                .flowCode(FLOW_CODE)
                .version(1)
                .configType(SamplingConfigType.DRY_RUN.getCode())
                .build();

        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(expiredVersions);
        when(flowRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(flow);
        when(flowVersionRepository.findSamplingConfig(FLOW_CODE, 1, SamplingConfigType.DRY_RUN.getCode()))
                .thenReturn(samplingConfig);

        dryRunExpireJob.checkExpiredDryRuns();

        verify(flowVersionRepository).findExpiredDryRunVersions(any(Date.class));
        verify(flowRepository).findByFlowCode(FLOW_CODE);
        verify(flowVersionRepository).updateVersion(expiredVersion);
        verify(flowVersionRepository).updateSamplingConfig(samplingConfig);
        verify(flowVersionLogService).submit(any());
    }

    /**
     * 测试空跑到期检查 - 多个过期版本。
     */
    @Test
    public void testCheckExpiredDryRuns_MultipleExpiredVersions() {
        FlowVersion expiredVersion2 = FlowVersion.builder()
                .id(2L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(2)
                .status(FlowVersionStatus.DRY_RUN.getCode())
                .build();

        List<FlowVersion> expiredVersions = Arrays.asList(expiredVersion, expiredVersion2);

        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(expiredVersions);
        when(flowRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(flow);

        dryRunExpireJob.checkExpiredDryRuns();

        verify(flowVersionRepository, times(2)).updateVersion(any(FlowVersion.class));
        verify(flowVersionLogService, times(2)).submit(any());
    }

    /**
     * 测试空跑到期检查 - 流程已停用，跳过处理。
     */
    @Test
    public void testCheckExpiredDryRuns_FlowDisabled() {
        flow.setEnableStatus(FlowEnableStatus.DISABLED.getCode());

        List<FlowVersion> expiredVersions = Collections.singletonList(expiredVersion);

        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(expiredVersions);
        when(flowRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(flow);

        dryRunExpireJob.checkExpiredDryRuns();

        // 流程已停用，不应执行状态更新
        verify(flowVersionRepository, never()).updateVersion(any());
    }

    /**
     * 测试空跑到期检查 - 流程不存在，跳过处理。
     */
    @Test
    public void testCheckExpiredDryRuns_FlowNotFound() {
        List<FlowVersion> expiredVersions = Collections.singletonList(expiredVersion);

        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(expiredVersions);
        when(flowRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(null);

        dryRunExpireJob.checkExpiredDryRuns();

        // 流程不存在，不应执行状态更新
        verify(flowVersionRepository, never()).updateVersion(any());
    }

    /**
     * 测试空跑到期检查 - 状态更新异常，继续处理下一个。
     */
    @Test
    public void testCheckExpiredDryRuns_UpdateException_ContinueNext() {
        FlowVersion expiredVersion2 = FlowVersion.builder()
                .id(2L)
                .tenantCode(TENANT_CODE)
                .flowCode(FLOW_CODE)
                .version(2)
                .status(FlowVersionStatus.DRY_RUN.getCode())
                .build();

        List<FlowVersion> expiredVersions = Arrays.asList(expiredVersion, expiredVersion2);

        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenReturn(expiredVersions);
        when(flowRepository.findByFlowCode(FLOW_CODE))
                .thenReturn(flow);

        // 第一个版本处理失败
        doThrow(new RuntimeException("更新失败"))
                .when(flowVersionRepository).updateVersion(expiredVersion);

        dryRunExpireJob.checkExpiredDryRuns();

        // 即使第一个失败，第二个也应该被处理
        verify(flowVersionRepository, times(2)).updateVersion(any());
    }

    /**
     * 测试空跑到期检查 - 查询异常。
     */
    @Test
    public void testCheckExpiredDryRuns_QueryException() {
        when(flowVersionRepository.findExpiredDryRunVersions(any(Date.class)))
                .thenThrow(new RuntimeException("数据库查询失败"));

        // 不应抛出异常，应优雅处理
        dryRunExpireJob.checkExpiredDryRuns();

        verify(flowVersionRepository, never()).updateVersion(any());
    }
}
