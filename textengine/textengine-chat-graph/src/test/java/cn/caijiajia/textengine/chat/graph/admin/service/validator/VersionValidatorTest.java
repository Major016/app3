package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import cn.caijiajia.textengine.chat.graph.dao.FlowVersionRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * VersionValidator 单元测试。
 * <p>
 * 测试范围：纯业务规则校验方法。
 * <p>
 * 注意：存在性校验已移至 Service 层，Validator 只负责业务规则校验。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
@RunWith(MockitoJUnitRunner.class)
public class VersionValidatorTest {

    @Mock
    private FlowVersionRepository flowVersionRepository;

    @InjectMocks
    private VersionValidator versionValidator;

    private FlowVersion testVersion;

    /**
     * 测试前初始化。
     */
    @Before
    public void setUp() {
        testVersion = FlowVersion.builder()
                .id(1L)
                .tenantCode("TENANT_001")
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.DRAFT.getCode())
                .configContent("test config content")
                .remark("测试备注内容")
                .build();
    }

    // ==================== ensureEndDryRunAllowed 测试 ====================

    @Test
    public void testEnsureEndDryRun_Allowed_Success() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRY_RUN.getCode())
                .build();

        versionValidator.ensureEndDryRunAllowed(version);
    }

    @Test
    public void testEnsureEndDryRunning_NotDryRunAllowed() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        try {
            versionValidator.ensureEndDryRunAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    // ==================== ensureCanStartDryRun 测试 ====================

    @Test
    public void testEnsureStartDryRun_Allowed_Draft() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRAFT.getCode())
                .definitionContent("test config")
                .build();

        versionValidator.ensureStartDryRunAllowed(version);
    }

    @Test
    public void testEnsureStartDryRun_DryRunAllowedDone() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .definitionContent("test config")
                .build();

        versionValidator.ensureStartDryRunAllowed(version);
    }

    @Test
    public void testEnsureStartDryRun_Allowed_InvalidStatus() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.PUBLISHED.getCode())
                .definitionContent("test config")
                .build();

        try {
            versionValidator.ensureStartDryRunAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    // ==================== ensureCanUpdate 测试 ====================

    @Test
    public void testEnsureUpdate_Allowed_Success() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        versionValidator.ensureUpdateAllowed(version);
    }

    @Test
    public void testEnsureUpdate_Allowed_NotDraft() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.PUBLISHED.getCode())
                .build();

        try {
            versionValidator.ensureUpdateAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    // ==================== ensureCanAdjustGray 测试 ====================

    @Test
    public void testEnsureAdjustGray_Allowed_Success() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.GRAY.getCode())
                .build();

        versionValidator.ensureAdjustGrayAllowed(version);
    }

    @Test
    public void testEnsureAdjustGray_NotGrayAllowed() {
        FlowVersion version = FlowVersion.builder()
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        try {
            versionValidator.ensureAdjustGrayAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    // ==================== ensurePublishAllowed 测试 ====================

    /**
     * 测试首版本发布：无其他已发布版本时，可从空跑结束直接发布。
     */
    @Test
    public void testEnsurePublishAllowed_FirstVersion_DryRunDone() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .build();

        versionValidator.ensurePublishAllowed(version);
    }

    /**
     * 测试普通版本发布：有其他已发布版本时，只能从灰度中发布。
     */
    @Test
    public void testEnsurePublishAllowed_NormalVersion_Gray() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.GRAY.getCode())
                .build();

        versionValidator.ensurePublishAllowed(version);
    }

    /**
     * 测试首版本发布失败：首版本不能从灰度中发布（应该直接从空跑结束发布）。
     */
    @Test
    public void testEnsurePublishAllowed_FirstVersion_FromGray_ShouldFail() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.GRAY.getCode())
                .build();

        try {
            versionValidator.ensurePublishAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    /**
     * 测试普通版本发布失败：普通版本不能从空跑结束直接发布（必须先灰度）。
     */
    @Test
    public void testEnsurePublishAllowed_NormalVersion_FromDryRunDone_ShouldFail() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .build();

        try {
            versionValidator.ensurePublishAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    /**
     * 测试发布失败：草稿状态不允许发布。
     */
    @Test
    public void testEnsurePublishAllowed_InvalidStatus_Draft() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        try {
            versionValidator.ensurePublishAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    // ==================== 业务规则校验方法测试（需调用Repository） ====================

    // ==================== ensureCanCreate 测试 ====================

    @Test
    public void testEnsureCreate_Allowed_Success() {
        when(flowVersionRepository.existsByFlowCodeAndStatus("test_flow", FlowVersionStatus.PUBLISHED.getCode()))
                .thenReturn(true);
        when(flowVersionRepository.countByFlowCodeAndStatuses(eq("test_flow"), anyList()))
                .thenReturn(0L);

        versionValidator.ensureCreateAllowed("test_flow");
    }

    @Test
    public void testEnsureCreate_Allowed_NoPublishedVersion() {
        when(flowVersionRepository.existsByFlowCodeAndStatus("test_flow", FlowVersionStatus.PUBLISHED.getCode()))
                .thenReturn(false);

        try {
            versionValidator.ensureCreateAllowed("test_flow");
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.NO_PUBLISHED_VERSION.getCode(), e.getCode());
        }
    }

    @Test
    public void testEnsureCreate_Allowed_HasActiveVersion() {
        when(flowVersionRepository.existsByFlowCodeAndStatus("test_flow", FlowVersionStatus.PUBLISHED.getCode()))
                .thenReturn(true);
        when(flowVersionRepository.countByFlowCodeAndStatuses(eq("test_flow"), anyList()))
                .thenReturn(1L);

        try {
            versionValidator.ensureCreateAllowed("test_flow");
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.HAS_IN_PROGRESS_VERSION.getCode(), e.getCode());
        }
    }

    // ==================== ensureCanDelete 测试 ====================

    @Test
    public void testEnsureDelete_Allowed_Success() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        when(flowVersionRepository.countByFlowCode("test_flow")).thenReturn(2L);

        versionValidator.ensureDeleteAllowed(version);
    }

    @Test
    public void testEnsureDelete_Allowed_NotDraft() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.PUBLISHED.getCode())
                .build();

        try {
            versionValidator.ensureDeleteAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    @Test
    public void testEnsureDelete_Allowed_OnlyVersion() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(1)
                .status(FlowVersionStatus.DRAFT.getCode())
                .build();

        when(flowVersionRepository.countByFlowCode("test_flow")).thenReturn(1L);

        try {
            versionValidator.ensureDeleteAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_DELETE_ONLY_VERSION.getCode(), e.getCode());
        }
    }

    // ==================== ensureCanStartGray(FlowVersion) 测试 ====================

    /**
     * 测试 ensureCanStartGray(FlowVersion) 正常通过。
     */
    @Test
    public void testEnsureStartGrayAllowedWithVersion_Success() {
        FlowVersion currentVersion = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .definitionContent("test config")
                .build();

        when(flowVersionRepository.countOtherPublishedVersions("test_flow", 2)).thenReturn(1);

        versionValidator.ensureStartGrayAllowed(currentVersion);
    }

    /**
     * 测试 ensureCanStartGray(FlowVersion) 版本状态非空跑结束时抛异常。
     */
    @Test
    public void testEnsureStartGrayAllowedWithVersion_NotDryRunDone() {
        FlowVersion version = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.DRAFT.getCode())
                .definitionContent("test config")
                .build();

        try {
            versionValidator.ensureStartGrayAllowed(version);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.VERSION_STATUS_NOT_ALLOWED.getCode(), e.getCode());
        }
    }

    /**
     * 测试 ensureCanStartGray(FlowVersion) 无其他已发布版本时抛异常。
     */
    @Test
    public void testEnsureStartGrayAllowedWithVersion_NoOtherPublishedVersion() {
        FlowVersion currentVersion = FlowVersion.builder()
                .flowCode("test_flow")
                .version(2)
                .status(FlowVersionStatus.DRY_RUN_DONE.getCode())
                .definitionContent("test config")
                .build();

        when(flowVersionRepository.countOtherPublishedVersions("test_flow", 2)).thenReturn(0);

        try {
            versionValidator.ensureStartGrayAllowed(currentVersion);
            fail("应该抛出 CsFlowBizException 异常");
        } catch (CsFlowBizException e) {
            assertEquals(CsFlowErrorCode.NO_PUBLISHED_VERSION.getCode(), e.getCode());
        }
    }

}
