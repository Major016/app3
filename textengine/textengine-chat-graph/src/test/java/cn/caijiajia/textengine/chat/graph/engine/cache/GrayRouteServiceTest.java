package cn.caijiajia.textengine.chat.graph.engine.cache;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.textengine.chat.graph.admin.model.FlowVersionWithSamplingModel;
import cn.caijiajia.textengine.chat.graph.admin.model.SamplingConfigModel;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingMethod;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * GrayRouteService 单元测试。
 *
 * @author AI
 * @date 2026-05-09
 */
@RunWith(MockitoJUnitRunner.class)
public class GrayRouteServiceTest {

    @InjectMocks
    private GrayRouteService grayRouteService;

    @Mock
    private RedisClient redisClient;

    @Mock
    private RedisOperations<String, String> redisOps;

    @Mock
    private ValueOperations<String, String> valueOps;

    private FlowVersionWithSamplingModel publishedVersion;
    private String uid;

    @Before
    public void setUp() {
        uid = "U12345";
        publishedVersion = buildVersion(1L, 1, FlowVersionStatus.PUBLISHED, Collections.emptyList());
        when(redisClient.getRedisOps()).thenReturn(redisOps);
        when(redisOps.opsForValue()).thenReturn(valueOps);
    }

    @Test
    public void routeShouldReturnPublishedWhenOnlyPublishedExists() {
        List<FlowVersionWithSamplingModel> versions = buildList(publishedVersion);

        FlowVersionWithSamplingModel result = grayRouteService.route(versions, uid);

        assertSame(publishedVersion, result);
    }

    @Test
    public void routeShouldReturnGrayWhenHitRatio() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.RATIO)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.GRAY, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenGrayRatioNotHit() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.RATIO)
                .samplingValue(0)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenGrayNoConfig() {
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.emptyList());

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenGrayConfigExpired() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.RATIO)
                .samplingValue(100)
                .startAt(new Date(System.currentTimeMillis() - 86400000L))
                .endAt(new Date(System.currentTimeMillis() - 3600000L))
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void routeShouldThrowWhenNoPublishedVersion() {
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.emptyList());

        grayRouteService.route(buildList(grayVersion), uid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void routeShouldThrowWhenNullList() {
        grayRouteService.route(null, uid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void routeShouldThrowWhenEmptyList() {
        grayRouteService.route(Collections.emptyList(), uid);
    }

    @Test
    public void routeShouldReturnGrayWhenCountSamplingWithinLimit() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        when(valueOps.increment(anyString(), eq(1L))).thenReturn(50L);

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.GRAY, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenCountSamplingExceedsLimit() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        when(valueOps.increment(anyString(), eq(1L))).thenReturn(101L);

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenCountSamplingValueIsZero() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(0)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenCountSamplingRedisError() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        when(valueOps.increment(anyString(), eq(1L))).thenThrow(new RuntimeException("Redis connection error"));

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldReturnPublishedWhenUnknownSamplingType() {
        FlowVersionWithSamplingModel grayVersion = buildVersionWithNullSamplingType(2L, 2, FlowVersionStatus.GRAY);

        FlowVersionWithSamplingModel result = grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        assertEquals(FlowVersionStatus.PUBLISHED, result.getStatus());
    }

    @Test
    public void routeShouldSetExpireOnFirstCountIncrement() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        when(valueOps.increment(anyString(), eq(1L))).thenReturn(1L);

        grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        verify(redisOps).expire(anyString(), anyLong(), any());
    }

    @Test
    public void routeShouldNotSetExpireOnSubsequentCountIncrement() {
        SamplingConfigModel grayConfig = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(FlowSamplingMethod.COUNT)
                .samplingValue(100)
                .build();
        FlowVersionWithSamplingModel grayVersion = buildVersion(2L, 2, FlowVersionStatus.GRAY, Collections.singletonList(grayConfig));

        when(valueOps.increment(anyString(), eq(1L))).thenReturn(5L);

        grayRouteService.route(buildList(publishedVersion, grayVersion), uid);

        verify(redisOps, never()).expire(anyString(), anyLong(), any());
    }

    private List<FlowVersionWithSamplingModel> buildList(FlowVersionWithSamplingModel... versions) {
        List<FlowVersionWithSamplingModel> list = new ArrayList<>();
        Collections.addAll(list, versions);
        return list;
    }

    private FlowVersionWithSamplingModel buildVersion(Long versionId, Integer version,
                                                       FlowVersionStatus status,
                                                       List<SamplingConfigModel> samplingConfigs) {
        return FlowVersionWithSamplingModel.builder()
                .flowVersionId(versionId)
                .version(version)
                .status(status)
                .configContent("{}")
                .samplingConfigs(samplingConfigs)
                .build();
    }

    private FlowVersionWithSamplingModel buildVersionWithNullSamplingType(Long versionId, Integer version,
                                                                          FlowVersionStatus status) {
        SamplingConfigModel config = SamplingConfigModel.builder()
                .samplingConfigId(10L)
                .configType(FlowSamplingConfigType.GRAY)
                .samplingType(null)
                .samplingValue(100)
                .build();
        return buildVersion(versionId, version, status, Collections.singletonList(config));
    }
}
