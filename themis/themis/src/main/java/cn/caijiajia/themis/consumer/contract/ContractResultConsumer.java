package cn.caijiajia.themis.consumer.contract;

import cn.caijiajia.contract.common.constant.ContractCreatedRespCodeEnum;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.enums.ContractStatus;
import cn.caijiajia.themis.infrastructure.themis.dao.MedContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.MedContractInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Date;

/**
 * 协议接收信息
 */
@Slf4j
@Component
public class ContractResultConsumer implements MessageListener {

    @Autowired
    private MedContractInfoDAO medContractInfoDAO;
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("接收到消息：{}", messageBody);
        // 解析消息
        ContractCreatedRespV2 contractCreatedRespV2 = JsonUtil.readValue(messageBody, new TypeReference<ContractCreatedRespV2>() {
        });

        if (contractCreatedRespV2 == null) {
            log.error("read json error:{}", messageBody);
            return;
        }
        try {
            // 遍历
            contractCreatedRespV2.getSnapshotRespList().forEach(snapshotResp -> {
                // 根据业务流水号查询
                MedContractInfo medContractInfo = medContractInfoDAO.queryByContractSerial(snapshotResp.getBizSerial());
                // 如果存在且状态为成功
                if(medContractInfo!=null && ContractCreatedRespCodeEnum.S.name().equals(snapshotResp.getStatus())){
                    // 更新
                    medContractInfo.setContractNo(snapshotResp.getParams().get("contractNoNew"));
                    medContractInfo.setContractStatus(ContractStatus.SIGN.getCode());
                    medContractInfo.setUpdatedAt(new Date());
                    medContractInfoDAO.updateByPrimaryKeySelective(medContractInfo);
                }else if(medContractInfo!=null && ContractCreatedRespCodeEnum.F.name().equals(snapshotResp.getStatus())){
                    // 更新
                    medContractInfo.setContractStatus(ContractStatus.FAIL.getCode());
                    medContractInfo.setUpdatedAt(new Date());
                    medContractInfoDAO.updateByPrimaryKeySelective(medContractInfo);
                }
            });
        } catch (CjjClientException e) {
            log.warn("warn,contractCreatedRespV2:{}", contractCreatedRespV2, e);
        } catch (Exception e) {
            log.error("error,contractCreatedRespV2:{}", contractCreatedRespV2, e);
        }
    }
}
