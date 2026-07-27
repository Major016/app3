package cn.caijiajia.themis.application.service.mediate.distribute;

import cn.caijiajia.themis.domain.enums.ContractStatus;
import cn.caijiajia.themis.domain.enums.MedContractType;
import cn.caijiajia.themis.infrastructure.themis.dao.MedContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedOrderInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.mapper.MedContractInfoMapper;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 调解订单
 * @author qiumingli
 * @date 2024/8/1
 */
@Slf4j
@Service
public class MedOrderInfoService {

    @Resource
    private MedOrderInfoDAO medOrderInfoDAO;


    /**
     * 根据调解流水号获取调解订单
     * @param medSerial 调解流水号
     * @return List<MedOrderInfo>
     */
    public List<MedOrderInfo> getListByMedSerial(String medSerial) {
        MedOrderInfoExample example = new MedOrderInfoExample();
        MedOrderInfoExample.Criteria criteria = example.createCriteria();
        criteria.andMedSerialEqualTo(medSerial);
        return medOrderInfoDAO.selectByExample(example);
    }

}
