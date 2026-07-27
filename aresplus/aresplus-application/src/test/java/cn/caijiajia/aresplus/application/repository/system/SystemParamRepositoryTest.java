package cn.caijiajia.aresplus.application.repository.system;

import cn.caijiajia.aresplus.dto.enums.CommonState;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcSystemParamMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcSystemParam;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * @author shijianpeng
 */
class SystemParamRepositoryTest {
    @Mock
    PlcSystemParamMapper plcSystemParamMapper;
    @InjectMocks
    SystemParamRepository systemParamRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetCodeAndValueMap() {
        PlcSystemParam plcSystemParam = new PlcSystemParam();
        plcSystemParam.setParamCode("1");
        plcSystemParam.setParamName("1");
        plcSystemParam.setParamValue("1");
        when(plcSystemParamMapper.selectSimpleByParamCode(any(List.class), anyString())).thenReturn(Collections.singletonList(plcSystemParam));

        Map<String, String> result = systemParamRepository.getCodeAndValueMap(Arrays.<String>asList("paramCodeList"));
        Assertions.assertEquals(new HashMap<String, String>() {{
            put("1", "1");
        }}, result);
    }

    @Test
    void testSelectSimpleByParamCode() {
        List<PlcSystemParam> plcSystemParamList = Arrays.<PlcSystemParam>asList(new PlcSystemParam());
        when(plcSystemParamMapper.selectSimpleByParamCode(any(List.class), anyString())).thenReturn(plcSystemParamList);

        List<PlcSystemParam> result = systemParamRepository.selectSimpleByParamCode(Arrays.<String>asList("paramCodeList"), CommonState.ENABLED);
        Assertions.assertEquals(plcSystemParamList, result);
    }

    @Test
    void testFindParamValueByParamCode() {
        when(plcSystemParamMapper.findParamValueByParamCode(anyString())).thenReturn("replaceMeWithExpectedResult");

        String result = systemParamRepository.findParamValueByParamCode("paramCode");
        Assertions.assertEquals("replaceMeWithExpectedResult", result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme