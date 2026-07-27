package cn.caijiajia.aresplus.application.repository.caseinfo;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseInfoConverter;
import cn.caijiajia.aresplus.domain.bo.caseinfo.NextCasePoolResultBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.TelAllCasePoolResultBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.TelPersonalCasePoolResultBo;
import cn.caijiajia.aresplus.domain.bo.caseinfo.TelTeamCasePoolResultBo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.AllCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.NextCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.PersonalCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.TeamCaseInfoQueryVo;
import cn.caijiajia.aresplus.dto.req.caseinfo.TelPersonalCasePoolRequestBase;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelAllCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelTeamCasePoolResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordExtMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoRecordMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseInfoRecordExt;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/**
 * @author
 */
class CaseInfoRecordRepositoryTest {
    @Mock
    ModelMapper modelMapper;
    @Mock
    PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Mock
    PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Mock
    CaseInfoConverter caseInfoConverter;
    @InjectMocks
    CaseInfoRecordRepository caseInfoRecordRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testQueryPersonalCaseByCondition() {
        when(plcCaseInfoRecordMapper.queryPersonalCasesByCondition(any(PersonalCaseInfoQueryVo.class))).thenReturn(Arrays.<TelPersonalCasePoolResultBo>asList(new TelPersonalCasePoolResultBo()));
        when(plcCaseInfoRecordExtMapper.selectCaseRemark(any(List.class))).thenReturn(Arrays.<PlcCaseInfoRecordExt>asList(new PlcCaseInfoRecordExt()));
        when(caseInfoConverter.toTelPersonalCasePoolResponse(any(TelPersonalCasePoolResultBo.class))).thenReturn(new TelPersonalCasePoolResponse());
        when(caseInfoConverter.toTelPersonalCasePoolResponse(any(List.class))).thenReturn(Arrays.<TelPersonalCasePoolResponse>asList(new TelPersonalCasePoolResponse()));

        PageInfo<TelPersonalCasePoolResponse> result = caseInfoRecordRepository.queryPersonalCaseByCondition(new TelPersonalCasePoolRequestBase(), new PersonalCaseInfoQueryVo());
        Assertions.assertNotNull(result);
    }

    @Test
    void testQueryIfCaseExists() {
        when(plcCaseInfoRecordMapper.queryCaseIfExists(any(NextCaseInfoQueryVo.class))).thenReturn(1);

        boolean result = caseInfoRecordRepository.queryIfCaseExists(new NextCaseInfoQueryVo());
        Assertions.assertEquals(true, result);
    }

    @Test
    void testQueryNextCaseNumberByCondition() {
        when(plcCaseInfoRecordMapper.queryNextCaseNumber(any(NextCaseInfoQueryVo.class))).thenReturn(Arrays.<NextCasePoolResultBo>asList(new NextCasePoolResultBo()));

        List<NextCasePoolResultBo> result = caseInfoRecordRepository.queryNextCaseNumberByCondition(new NextCaseInfoQueryVo());
        Assertions.assertEquals(Arrays.<NextCasePoolResultBo>asList(new NextCasePoolResultBo()), result);
    }

    @Test
    void testQueryAllCaseByCondition() {
        when(modelMapper.map(any(Object.class), any(Type.class))).thenReturn(new ArrayList<>());
        when(plcCaseInfoRecordMapper.queryAllCasesByCondition(any(AllCaseInfoQueryVo.class))).thenReturn(Arrays.<TelAllCasePoolResultBo>asList(new TelAllCasePoolResultBo()));

        List<TelAllCasePoolResponse> result = caseInfoRecordRepository.queryAllCaseByCondition(new AllCaseInfoQueryVo());
        Assertions.assertEquals(new ArrayList<>(), result);
    }

    @Test
    void testQueryAllCaseCount() {
        when(plcCaseInfoRecordMapper.queryAllCaseCountByCondition(any(AllCaseInfoQueryVo.class))).thenReturn(Long.valueOf(1));

        Long result = caseInfoRecordRepository.queryAllCaseCount(new AllCaseInfoQueryVo());
        Assertions.assertEquals(Long.valueOf(1), result);
    }

    @Test
    void testQueryTeamCaseByCondition() {
        when(plcCaseInfoRecordMapper.queryTeamCasesByCondition(any(TeamCaseInfoQueryVo.class))).thenReturn(Arrays.<TelTeamCasePoolResultBo>asList(new TelTeamCasePoolResultBo()));
        when(plcCaseInfoRecordExtMapper.selectCaseRemark(any(List.class))).thenReturn(Arrays.<PlcCaseInfoRecordExt>asList(new PlcCaseInfoRecordExt()));
        when(caseInfoConverter.toTelTeamCasePoolResultBo(any(TelTeamCasePoolResultBo.class))).thenReturn(new TelTeamCasePoolResponse());
        when(caseInfoConverter.toTelTeamCasePoolResultBo(any(List.class))).thenReturn(Arrays.<TelTeamCasePoolResponse>asList(new TelTeamCasePoolResponse()));

        List<TelTeamCasePoolResponse> result = caseInfoRecordRepository.queryTeamCaseByCondition(new TeamCaseInfoQueryVo());
        Assertions.assertEquals(Arrays.<TelTeamCasePoolResponse>asList(new TelTeamCasePoolResponse()), result);
    }

    @Test
    void testQueryTeamCaseCount() {
        when(plcCaseInfoRecordMapper.queryTeamCaseCountByCondition(any(TeamCaseInfoQueryVo.class))).thenReturn(Long.valueOf(1));

        Long result = caseInfoRecordRepository.queryTeamCaseCount(new TeamCaseInfoQueryVo());
        Assertions.assertEquals(Long.valueOf(1), result);
    }

    @Test
    void testSelectCaseNumberByUserId() {
        when(plcCaseInfoRecordMapper.selectCaseNumberByUserId(anyLong(), anyString())).thenReturn(Arrays.<String>asList("replaceMeWithExpectedResult"));

        List<String> result = caseInfoRecordRepository.selectCaseNumberByUserId(Long.valueOf(1), "tenantCode");
        Assertions.assertEquals(Arrays.<String>asList("replaceMeWithExpectedResult"), result);
    }

    @Test
    void testCountCaseNumberByUserId() {
        when(plcCaseInfoRecordMapper.countCaseNumberByUserId(anyLong(), anyString())).thenReturn(Long.valueOf(1));

        Long result = caseInfoRecordRepository.countCaseNumberByUserId(Long.valueOf(1), "tenantCode");
        Assertions.assertEquals(Long.valueOf(1), result);
    }

    @Test
    void testSelectUidByUserId() {
        when(plcCaseInfoRecordMapper.selectUidByUserId(anyLong(), anyString())).thenReturn(Arrays.<String>asList("replaceMeWithExpectedResult"));

        List<String> result = caseInfoRecordRepository.selectUidByUserId(Long.valueOf(1), "tenantCode");
        Assertions.assertEquals(Arrays.<String>asList("replaceMeWithExpectedResult"), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme