package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.AresjobFeignClient;
import cn.fintecher.fplms.service.model.request.ManualAllotCaseRequest;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class OutSourceManualAllotServiceTest {


    @InjectMocks
    private OutSourceManualAllotService outSourceManualAllotService;

    @Mock
    private ManualAllotForMajorService manualAllotForMajorService;
    @Mock
    private AllotCaseService allotCaseService;
    @Mock
    private Configs configs;
    @Mock
    private AresjobFeignClient aresjobFeignClient;
    @Mock
    private AresPlusFeignClient aresPlusFeignClient;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private ModelMapper modelMapper;


    @Test
    public void outSourceManualAllotForMajorTest(){
        ManualAllotCaseRequest manualAllotCaseRequest = new ManualAllotCaseRequest();
        UserModel userModel = new UserModel();
        manualAllotCaseRequest.setDistributionMode(DistributionMode.NUMBER_AVERAGE);
        manualAllotCaseRequest.setCaseNumbers(Lists.newArrayList("111"));
        Set<HandleResponse> HandleResponse = new HashSet<>();
        HandleResponse.add(new HandleResponse());
        manualAllotCaseRequest.setHandleResponses(HandleResponse);
        manualAllotCaseRequest.setTurnProperty(TurnProperty.MAJOR);
        manualAllotCaseRequest.setAssistDays(2);
        List<User> userList = Lists.newArrayList();
        User user = new User();
        user.setId(1l);
        user.setProportion(new BigDecimal(1));
        userList.add(new User());
        when(manualAllotForMajorService.proportionAllNull(any())).thenReturn(false);
        when(allotCaseService.collectionFiltration(any())).thenReturn(userList);
        when(configs.getAresAllocationConfig()).thenReturn("1");
        doNothing().when(aresjobFeignClient).caseAllot(any());
        when(caseInfoRepository.findAll(QCaseInfo.caseInfo.caseNumber.in(manualAllotCaseRequest.getCaseNumbers())))
                .thenReturn(Lists.newArrayList());
        HandleResponse handleResponse = new HandleResponse();
        handleResponse.setId(user.getId());
        handleResponse.setProportion(user.getProportion());
        List<HandleResponse> handleResponses = Lists.newArrayList(handleResponse);
        Type type = new TypeToken<List<HandleResponse>>() {
        }.getType();
        when(modelMapper.map(userList,type)).thenReturn(handleResponses);
        outSourceManualAllotService.outSourceManualAllot(manualAllotCaseRequest, userModel);
    }


    @Test
    public void outSourceManualAllotForAssistTest(){
        ManualAllotCaseRequest manualAllotCaseRequest = new ManualAllotCaseRequest();
        UserModel userModel = new UserModel();
        manualAllotCaseRequest.setDistributionMode(DistributionMode.NUMBER_AVERAGE);
        manualAllotCaseRequest.setCaseNumbers(Lists.newArrayList("111"));
        Set<HandleResponse> HandleResponse = new HashSet<>();
        HandleResponse.add(new HandleResponse());
        manualAllotCaseRequest.setHandleResponses(HandleResponse);
        manualAllotCaseRequest.setTurnProperty(TurnProperty.ASSIST);
        manualAllotCaseRequest.setAssistDays(2);
        List<User> userList = Lists.newArrayList();
        userList.add(new User());
        when(manualAllotForMajorService.proportionAllNull(any())).thenReturn(false);
        doNothing().when(aresPlusFeignClient).outSourceManualAllot(any(), any());
        when(caseInfoRepository.findAll(QCaseInfo.caseInfo.caseNumber.in(manualAllotCaseRequest.getCaseNumbers())))
                .thenReturn(Lists.newArrayList());
        outSourceManualAllotService.outSourceManualAllot(manualAllotCaseRequest, userModel);
    }


}
