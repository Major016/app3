package cn.caijiajia.aresplus.application.service.esign;

import cn.caijiajia.aresplus.application.converter.contract.ContractConverter;
import cn.caijiajia.aresplus.dto.vo.contract.ContractVO;
import cn.caijiajia.contract.common.req.ContractStaticReq;
import cn.caijiajia.contract.common.resp.ContractStaticResp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 协议处理公共类
 *
 * @author wangdayong
 */
@Slf4j
@Service
public class EsignService {

    @Resource
    private EsignFeignDelegator esignFeignDelegator;
    @Resource
    private ContractConverter contractConverter;
    @Resource
    private ContractFeignClient contractFeignClient;

    /**
     * 协议目录
     * @param sceneCode 场景
     * @param scenePeriods 子场景
     * @return contractCode 协议code contractName协议名字
     */
    public List<ContractVO> queryTemplatesByStaticMappingRule(String sceneCode, String scenePeriods){
        // 根据场景Code，获取协议
        TemplateByStaticMappingRuleForm templateByStaticMappingRuleForm = TemplateByStaticMappingRuleForm.builder()
                .sceneCode(sceneCode)
                .scenePeriods(Collections.singletonList(scenePeriods))
                .fromApp("mini_program")
                .needGenerate(Boolean.FALSE)
                .build();

        List<SceneTemplateResp> sceneTemplateRespList = esignFeignDelegator.queryTemplatesByStaticMappingRule(templateByStaticMappingRuleForm);
        if (CollectionUtils.isNotEmpty(sceneTemplateRespList)) {
            return contractConverter.toContractVOList(sceneTemplateRespList);
        }
        // resp
        return Collections.emptyList();
    }

    public ContractStaticResp getStaticContractContent(ContractStaticReq contractStaticReq) {
        return contractFeignClient.getStaticContractContent(contractStaticReq);
    }
}
