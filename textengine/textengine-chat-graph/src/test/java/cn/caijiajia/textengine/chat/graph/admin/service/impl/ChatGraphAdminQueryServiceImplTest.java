package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryReq;
import cn.caijiajia.textengine.chat.graph.admin.model.EffectiveFlowQueryResp;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.admin.model.SamplingConfigModel;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingMethod;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowVersionMapper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * ChatGraphAdminQueryServiceImpl 单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
@RunWith(MockitoJUnitRunner.class)
public class ChatGraphAdminQueryServiceImplTest {

    @Mock
    private FlowVersionMapper flowVersionMapper;

    @InjectMocks
    private ChatGraphAdminQueryServiceImpl service;

    private EffectiveFlowQueryReq req;

    @Before
    public void setUp() {
        req = EffectiveFlowQueryReq.builder().flowCode("test_flow").build();
    }

    @Test
    public void queryEffectiveFlowShouldReturnGroupedVersions() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildRow(1L, 1, "PUBLISHED", null, null, null, null, null));
        rows.add(buildRow(2L, 2, "GRAY", 10L, "GRAY", "RATIO", 30, 7));
        when(flowVersionMapper.selectEffectiveVersionsWithSampling("test_flow")).thenReturn(rows);

        EffectiveFlowQueryResp resp = service.queryEffectiveFlow(req);

        assertNotNull(resp);
        assertEquals("test_flow", resp.getFlowCode());
        assertEquals(2, resp.getVersions().size());

        FlowVersionWithSamplingModel published = resp.getVersions().get(0);
        assertEquals(Long.valueOf(1L), published.getFlowVersionId());
        assertEquals(Integer.valueOf(1), published.getVersion());
        assertEquals(FlowVersionStatus.PUBLISHED, published.getStatus());
        assertTrue(published.getSamplingConfigs().isEmpty());

        FlowVersionWithSamplingModel gray = resp.getVersions().get(1);
        assertEquals(Long.valueOf(2L), gray.getFlowVersionId());
        assertEquals(FlowVersionStatus.GRAY, gray.getStatus());
        assertEquals(1, gray.getSamplingConfigs().size());

        SamplingConfigModel grayConfig = gray.getSamplingConfigs().get(0);
        assertEquals(Long.valueOf(10L), grayConfig.getSamplingConfigId());
        assertEquals(FlowSamplingConfigType.GRAY, grayConfig.getConfigType());
        assertEquals(FlowSamplingMethod.RATIO, grayConfig.getSamplingType());
        assertEquals(Integer.valueOf(30), grayConfig.getSamplingValue());
    }

    @Test
    public void queryEffectiveFlowShouldHandleMultipleSamplingConfigsPerVersion() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildRow(1L, 1, "GRAY", 10L, "DRY_RUN", "RATIO", 10, 3));
        rows.add(buildRow(1L, 1, "GRAY", 11L, "GRAY", "COUNT", 100, null));
        when(flowVersionMapper.selectEffectiveVersionsWithSampling("test_flow")).thenReturn(rows);

        EffectiveFlowQueryResp resp = service.queryEffectiveFlow(req);

        assertEquals(1, resp.getVersions().size());
        FlowVersionWithSamplingModel version = resp.getVersions().get(0);
        assertEquals(2, version.getSamplingConfigs().size());
        assertEquals(FlowSamplingConfigType.DRY_RUN, version.getSamplingConfigs().get(0).getConfigType());
        assertEquals(FlowSamplingConfigType.GRAY, version.getSamplingConfigs().get(1).getConfigType());
    }

    @Test
    public void queryEffectiveFlowShouldReturnEmptyWhenNoData() {
        when(flowVersionMapper.selectEffectiveVersionsWithSampling("test_flow")).thenReturn(new ArrayList<>());

        EffectiveFlowQueryResp resp = service.queryEffectiveFlow(req);

        assertNotNull(resp);
        assertEquals("test_flow", resp.getFlowCode());
        assertTrue(resp.getVersions().isEmpty());
    }

    @Test
    public void queryEffectiveFlowShouldHandleNullRows() {
        when(flowVersionMapper.selectEffectiveVersionsWithSampling("test_flow")).thenReturn(null);

        EffectiveFlowQueryResp resp = service.queryEffectiveFlow(req);

        assertNotNull(resp);
        assertTrue(resp.getVersions().isEmpty());
    }

    @Test
    public void queryEffectiveFlowShouldHandleDryRunVersion() {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildRow(1L, 1, "DRY_RUN", 10L, "DRY_RUN", "COUNT", 100, 3));
        when(flowVersionMapper.selectEffectiveVersionsWithSampling("test_flow")).thenReturn(rows);

        EffectiveFlowQueryResp resp = service.queryEffectiveFlow(req);

        assertEquals(1, resp.getVersions().size());
        assertEquals(FlowVersionStatus.DRY_RUN, resp.getVersions().get(0).getStatus());
    }

    private Map<String, Object> buildRow(Long versionId, Integer version, String status,
                                           Long samplingConfigId, String configType,
                                           String samplingType, Integer samplingValue,
                                           Integer durationDays) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("versionId", versionId);
        row.put("flowCode", "test_flow");
        row.put("version", version);
        row.put("status", status);
        row.put("configContent", "{}");
        row.put("canvasLayout", "{}");
        row.put("remark", "test");
        row.put("publishedAt", null);
        row.put("samplingConfigId", samplingConfigId);
        row.put("configType", configType);
        row.put("samplingType", samplingType);
        row.put("samplingValue", samplingValue);
        row.put("durationDays", durationDays);
        row.put("startAt", null);
        row.put("endAt", null);
        return row;
    }
}
