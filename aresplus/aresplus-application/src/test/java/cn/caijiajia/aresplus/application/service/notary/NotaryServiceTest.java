package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.accountingoperation.feignclient.CustomerAccountAdjustFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRepository;
import cn.caijiajia.aresplus.application.repository.loaninfo.LoanInfoRepository;
import cn.caijiajia.aresplus.application.repository.notary.NotaryRepository;
import cn.caijiajia.aresplus.application.repository.stopcollection.StopCollectionRepository;
import cn.caijiajia.aresplus.application.service.reduction.ReductionService;
import cn.caijiajia.aresplus.domain.bo.config.ContractWhiteConfig;
import cn.caijiajia.aresplus.dto.model.NotaryConfigInfo;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentPlanMapper;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundopr.feignclient.CertQueryFeignClient;
import cn.caijiajia.imagedata.feignclient.ImagedataFeignClient;
import cn.sunline.feignclient.TnqBillClientV2;
import com.google.common.eventbus.AsyncEventBus;
import junit.framework.TestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;

/**
 * @author
 */
@RunWith(MockitoJUnitRunner.class)
public class NotaryServiceTest extends TestCase {
    @Mock
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Mock
    private LoanInfoRepository loanInfoRepository;
    @Mock
    private CaseInfoRepository caseInfoRepository;
    @Mock
    private TnqBillClientV2 tnqBillClientV2;
    @Mock
    private EsignFeignDelegator esignFeignDelegator;
    @Mock
    private StopCollectionRepository stopCollectionRepository;
    @Mock
    private ImagedataFeignClient imagedataFeignClient;
    @Mock
    private OssService ossService;
    @Mock
    private NotaryGwService notaryGwService;
    @Mock
    private NotaryRepository notaryRepository;
    @Mock
    private Configs configs;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private ContractFeignClient contractFeignClient;
    @Mock
    private CertQueryFeignClient certQueryFeignClient;
    @Mock
    private FeatureStoreService featureStoreService;
    @Mock
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Mock
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;
    @Mock
    private CustomerAccountAdjustFeignClient customerAccountAdjustFeignClient;
    @Mock
    private ReductionService reductionService;
    @Mock(name = "commonAsyncEventBus")
    private AsyncEventBus asyncEventBus;
    @Mock(name = "notaryUploadFileExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    private NotaryHandle notaryHandle;
    @InjectMocks
    private NotaryService notaryService;

    @Test(expected = Exception.class)
    public void uploadEsign() {
        // arrange
        String businessNo = "123";
        String businessMode = "GUARANTEE";
        String orderNo = "123";
        String uid = "123";
        Long userId = 1L;
        // config
        Map<String, List<String>> whiteProtocolTypeAndTag = new HashMap<>();
        whiteProtocolTypeAndTag.put("借款类-消费贷款合同", Arrays.asList("BANK_SEAL_ERROR"));
        whiteProtocolTypeAndTag.put("担保类-委托担保合同", Arrays.asList("BANK_SEAL_ERROR"));
        ContractWhiteConfig contractWhiteConfig = new ContractWhiteConfig();
        contractWhiteConfig.setBankCode("NJBANK");
        contractWhiteConfig.setWhiteProtocolTypeAndTag(whiteProtocolTypeAndTag);
        NotaryConfigInfo notaryConfigInfo = new NotaryConfigInfo();
        notaryConfigInfo.setContractWhiteConfigs(Collections.singletonList(contractWhiteConfig));

        notaryService.uploadEsign(businessNo, businessMode, orderNo, uid, userId);
    }

}