package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.service.support.FlowVersionConfigSupport;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.VersionValidator;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.common.constant.SamplingConfigType;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowSamplingConfig;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.log.service.FlowVersionLogService;
import cn.caijiajia.textengine.common.req.api.csflow.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.BDDMockito.doNothing;
import static org.mockito.Mockito.*;

/**
 * FlowVersionCommandServiceImpl 单元测试。
 * <p>
 * 测试范围：版本的写操作（创建、删除、更新、空跑、灰度、发布、回滚）。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 *   <li>业务规则校验由 Validator 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@RunWith(MockitoJUnitRunner.class)
public class FlowVersionCommandServiceImplTest {

    protected static final String TENANT_CODE = "test_tenant";
    protected static final String USER = "test_user";
    protected static final String FLOW_CODE = "vasRefundFlow";

    @Mock
    protected FlowVersionRepository flowVersionRepository;

    @Mock
    protected FlowRepository flowRepository;

    @Mock
    protected FlowVersionConfigSupport flowVersionConfigService;

    @Mock
    protected CommonValidator commonValidator;

    @Mock
    protected FlowValidator flowValidator;

    @Mock
    protected VersionValidator versionValidator;

    @Mock
    protected FlowVersionLogService flowVersionLogService;

    @InjectMocks
    private FlowVersionCommandServiceImpl flowVersionCommandService;

    @Before
    public void setUp() {
        ParameterThreadLocal.setTenantCode(TENANT_CODE);
        ParameterThreadLocal.setName(USER);
    }

    @After
    public void tearDown() {
        ParameterThreadLocal.clear();
    }

    // ======================== 创建版本测试 ========================

    /**
     * 测试创建版本成功。
     */
    @Test
    public void testCreateVersionSuccess() {
        VersionCreateReq req = VersionCreateReq.builder()
                .flowCode(FLOW_CODE).remark("创建新版本，备注不少于5个字").build();

        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();
        FlowVersion published = FlowVersion.builder().version(1)
                .status(FlowVersionStatus.PUBLISHED.getCode())
                .configContent("published config").build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureCreateAllowed(anyString());
        given(flowVersionRepository.findPublishedVersion(FLOW_CODE)).willReturn(published);
        given(flowVersionRepository.getMaxVersionNumber(FLOW_CODE)).willReturn(1);

        flowVersionCommandService.createVersion(req);

        verify(flowVersionRepository).saveVersion(any(FlowVersion.class));
    }

    /**
     * 测试创建版本失败-流程不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testCreateVersionFlowNotFound() {
        VersionCreateReq req = VersionCreateReq.builder()
                .flowCode("non_exist").remark("创建新版本备注").build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode("non_exist")).willReturn(null);

        flowVersionCommandService.createVersion(req);
    }

    // ======================== 删除版本测试 ========================

    /**
     * 测试删除版本成功。
     */
    @Test
    public void testDeleteVersionSuccess() {
        VersionDeleteReq req = VersionDeleteReq.builder().flowCode(FLOW_CODE).version(2).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.DRAFT.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureDeleteAllowed(any(FlowVersion.class));
        given(flowVersionRepository.deleteIfMatch(2L, FlowVersionStatus.DRAFT.getCode())).willReturn(1);

        flowVersionCommandService.deleteVersion(req);

        // 验证删除元数据（统计数据、引用信息）
        verify(flowVersionConfigService).clearMetaData(version);
        // 验证 CAS 删除版本
        verify(flowVersionRepository).deleteIfMatch(2L, FlowVersionStatus.DRAFT.getCode());
    }

    /**
     * 测试删除版本失败-版本不存在。
     */
    @Test(expected = CsFlowBizException.class)
    public void testDeleteVersionNotFound() {
        VersionDeleteReq req = VersionDeleteReq.builder().flowCode(FLOW_CODE).version(999).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        // mock 返回 null，让 getFlowVersion 抛出异常
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 999)).willReturn(null);

        flowVersionCommandService.deleteVersion(req);
    }

    // ======================== 空跑测试 ========================

    /**
     * 测试开始空跑成功-从草稿状态首次空跑。
     */
    @Test
    public void testStartDryRunSuccessFromDraft() {
        VersionDryRunStartReq req = VersionDryRunStartReq.builder()
                .flowCode(FLOW_CODE).version(1)
                .durationDays(3).samplingType("PERCENT").samplingValue(10).build();
        FlowVersion version = FlowVersion.builder().id(1L).flowCode(FLOW_CODE).version(1)
                .status(FlowVersionStatus.DRAFT.getCode())
                .configContent("valid config").build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 1)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureStartDryRunAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRAFT.getCode()))).willReturn(1);

        flowVersionCommandService.startDryRun(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRAFT.getCode()));
        verify(flowVersionRepository).saveSamplingConfig(any(FlowSamplingConfig.class));
    }

    /**
     * 测试开始空跑成功-从空跑结束状态再次空跑。
     */
    @Test
    public void testStartDryRunSuccessFromDryRunDone() {
        VersionDryRunStartReq req = VersionDryRunStartReq.builder()
                .flowCode(FLOW_CODE).version(1)
                .durationDays(5).samplingType("COUNT").samplingValue(100).build();
        FlowVersion version = FlowVersion.builder().id(1L).flowCode(FLOW_CODE).version(1)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .configContent("valid config").build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 1)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureStartDryRunAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRY_RUN_DONE.getCode()))).willReturn(1);

        flowVersionCommandService.startDryRun(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRY_RUN_DONE.getCode()));
        verify(flowVersionRepository).saveSamplingConfig(any(FlowSamplingConfig.class));
    }

    // ======================== 发布测试 ========================

    /**
     * 测试首版本发布成功。
     */
    @Test
    public void testPublishFirstVersionSuccess() {
        VersionPublishReq req = VersionPublishReq.builder().flowCode(FLOW_CODE).version(1).build();
        FlowVersion version = FlowVersion.builder().id(1L).flowCode(FLOW_CODE).version(1)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode()).build();
        Flow flow = Flow.builder().id(1L).flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.INITIALIZED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 1)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensurePublishAllowed(version);
        // 首版本发布，没有已发布版本
        given(flowVersionRepository.findPublishedVersion(FLOW_CODE)).willReturn(null);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), anyString())).willReturn(1);

        flowVersionCommandService.publishVersion(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), anyString());
        verify(flowRepository).updateByPrimaryKey(any(Flow.class));
    }

    // ======================== 更新版本测试 ========================

    /**
     * 测试更新版本成功-仅更新备注。
     */
    @Test
    public void testUpdateVersionSuccess() {
        VersionUpdateReq req = VersionUpdateReq.builder()
                .flowCode(FLOW_CODE).version(2)
                .remark("更新备注内容，不少于五个字").build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.DRAFT.getCode())
                .remark("原始备注").build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        // 注意：仅更新备注时不需要调用 ensureUpdateAllowed，因为它只检查配置内容/画布布局

        flowVersionCommandService.updateVersion(req);

        verify(flowVersionRepository).updateByPrimaryKey(any(FlowVersion.class));
    }

    // ======================== 结束空跑测试 ========================

    /**
     * 测试结束空跑成功。
     */
    @Test
    public void testEndDryRunSuccess() {
        VersionDryRunEndReq req = VersionDryRunEndReq.builder()
                .flowCode(FLOW_CODE).version(1).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();
        FlowVersion version = FlowVersion.builder().id(1L).flowCode(FLOW_CODE).version(1)
                .status(FlowVersionStatus.DRY_RUN.getCode()).build();
        FlowSamplingConfig samplingConfig = FlowSamplingConfig.builder()
                .id(1L).flowCode(FLOW_CODE).version(1)
                .configType(SamplingConfigType.DRY_RUN.getCode())
                .samplingType("PERCENT").samplingValue(10).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 1)).willReturn(version);
        doNothing().when(versionValidator).ensureEndDryRunAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), anyString())).willReturn(1);
        given(flowVersionRepository.findSamplingConfig(FLOW_CODE, 1, SamplingConfigType.DRY_RUN.getCode()))
                .willReturn(samplingConfig);
        doNothing().when(flowVersionRepository).updateSamplingConfig(any(FlowSamplingConfig.class));

        flowVersionCommandService.endDryRun(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), anyString());
        verify(flowVersionRepository).updateSamplingConfig(samplingConfig);
    }

    /**
     * 测试结束空跑成功-无采样配置。
     */
    @Test
    public void testEndDryRunSuccessWithoutSamplingConfig() {
        VersionDryRunEndReq req = VersionDryRunEndReq.builder()
                .flowCode(FLOW_CODE).version(1).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();
        FlowVersion version = FlowVersion.builder().id(1L).flowCode(FLOW_CODE).version(1)
                .status(FlowVersionStatus.DRY_RUN.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 1)).willReturn(version);
        doNothing().when(versionValidator).ensureEndDryRunAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), anyString())).willReturn(1);
        given(flowVersionRepository.findSamplingConfig(FLOW_CODE, 1, SamplingConfigType.DRY_RUN.getCode()))
                .willReturn(null);

        flowVersionCommandService.endDryRun(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), anyString());
        verify(flowVersionRepository, never()).updateSamplingConfig(any(FlowSamplingConfig.class));
    }

    // ======================== 开始灰度测试 ========================

    /**
     * 测试开始灰度成功。
     */
    @Test
    public void testStartGraySuccess() {
        VersionGrayStartReq req = VersionGrayStartReq.builder()
                .flowCode(FLOW_CODE).version(2)
                .samplingType("PERCENT").samplingValue(5).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureStartGrayAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), anyString())).willReturn(1);

        flowVersionCommandService.startGray(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), anyString());
        verify(flowVersionRepository).saveSamplingConfig(any(FlowSamplingConfig.class));
    }

    // ======================== 调整灰度采样测试 ========================

    /**
     * 测试调整灰度采样成功。
     */
    @Test
    public void testAdjustGraySamplingSuccess() {
        VersionGraySamplingReq req = VersionGraySamplingReq.builder()
                .flowCode(FLOW_CODE).version(2)
                .samplingType("COUNT").samplingValue(100).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.GRAY.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();
        FlowSamplingConfig samplingConfig = FlowSamplingConfig.builder()
                .id(1L).flowCode(FLOW_CODE).version(2)
                .configType(SamplingConfigType.GRAY.getCode())
                .samplingType("PERCENT").samplingValue(5).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureAdjustGrayAllowed(version);
        given(flowVersionRepository.findSamplingConfig(FLOW_CODE, 2, SamplingConfigType.GRAY.getCode()))
                .willReturn(samplingConfig);
        doNothing().when(flowVersionRepository).updateSamplingConfig(any(FlowSamplingConfig.class));

        flowVersionCommandService.adjustGraySampling(req);

        assertEquals("COUNT", samplingConfig.getSamplingType());
        assertEquals(Integer.valueOf(100), samplingConfig.getSamplingValue());
        verify(flowVersionRepository).updateSamplingConfig(samplingConfig);
    }

    /**
     * 测试调整灰度采样成功-无采样配置。
     */
    @Test
    public void testAdjustGraySamplingSuccessWithoutSamplingConfig() {
        VersionGraySamplingReq req = VersionGraySamplingReq.builder()
                .flowCode(FLOW_CODE).version(2)
                .samplingType("COUNT").samplingValue(100).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.GRAY.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureAdjustGrayAllowed(version);
        given(flowVersionRepository.findSamplingConfig(FLOW_CODE, 2, SamplingConfigType.GRAY.getCode()))
                .willReturn(null);

        flowVersionCommandService.adjustGraySampling(req);

        verify(flowVersionRepository, never()).updateSamplingConfig(any(FlowSamplingConfig.class));
    }

    // ======================== 回滚版本测试 ========================

    /**
     * 测试回滚版本成功-从空跑结束回滚。
     */
    @Test
    public void testRollbackVersionSuccessFromDryRunDone() {
        VersionRollbackReq req = VersionRollbackReq.builder()
                .flowCode(FLOW_CODE).version(2).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureRollBackAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRY_RUN_DONE.getCode()))).willReturn(1);

        flowVersionCommandService.rollbackVersion(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.DRY_RUN_DONE.getCode()));
    }

    /**
     * 测试回滚版本成功-从灰度中回滚。
     */
    @Test
    public void testRollbackVersionSuccessFromGray() {
        VersionRollbackReq req = VersionRollbackReq.builder()
                .flowCode(FLOW_CODE).version(2).build();
        FlowVersion version = FlowVersion.builder().id(2L).flowCode(FLOW_CODE).version(2)
                .status(FlowVersionStatus.GRAY.getCode()).build();
        Flow flow = Flow.builder().flowCode(FLOW_CODE)
                .enableStatus(FlowEnableStatus.ENABLED.getCode()).build();

        given(commonValidator.requireOperator()).willReturn(USER);
        given(flowRepository.findByFlowCode(FLOW_CODE)).willReturn(flow);
        given(flowVersionRepository.findByFlowCodeAndVersion(FLOW_CODE, 2)).willReturn(version);
        doNothing().when(flowValidator).ensureNotDisabled(flow);
        doNothing().when(versionValidator).ensureRollBackAllowed(version);
        given(flowVersionRepository.updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.GRAY.getCode()))).willReturn(1);

        flowVersionCommandService.rollbackVersion(req);

        verify(flowVersionRepository).updateIfMatch(any(FlowVersion.class), eq(FlowVersionStatus.GRAY.getCode()));
    }
}
