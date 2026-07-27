package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.PlcCustSnapshotTagsExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceFtpCustomerInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceFtpOrderInfoExtMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcPersonalContactMapper;
import cn.caijiajia.aresjob.feign.collection.CollectionFeignClient;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * @Auther: xiaqun
 * @Description: 外包数据同步业务处理逻辑
 * @Date: 14:34 2020/12/27
 */

@Service("outsourceSyncService")
public class OutsourceSyncService {
    private static final Logger logger = LoggerFactory.getLogger(OutsourceSyncService.class);

    @Autowired
    private PlcOutSourceFtpOrderInfoExtMapper plcOutSourceFtpOrderInfoExtMapper;

    @Autowired
    private CollectionFeignClient collectionFeignClient;

    @Autowired
    private PlcPersonalContactMapper plcPersonalContactMapper;

    @Autowired
    private PlcOutSourceFtpCustomerInfoExtMapper plcOutSourceFtpCustomerInfoExtMapper;

    @Autowired
    private PlcCustSnapshotTagsExtMapper plcCustSnapshotTagsExtMapper;
    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;

    /**
     * 处理委外客户及订单数据并落库
     *
     * @param customerTemps
     */
    public void handleOutsourceData(List<PlcOutSourceCustomerTemp> customerTemps, UserModel userModel) {List<PlcOutSourceFtpCustomerInfo> customerInfoList = new ArrayList<>();
        try {
            for (PlcOutSourceCustomerTemp outSourceCustomerTemp:customerTemps) {
                PlcOutSourceFtpCustomerInfo  info= new PlcOutSourceFtpCustomerInfo();
                PlcOutsourceCustomerInfoResp caseInfoForOutsource = collectionChannelFeignClient.getCaseInfoForOutsource(outSourceCustomerTemp.getUid(), outSourceCustomerTemp.getTenantCode());
                BeanUtils.copyProperties(caseInfoForOutsource,info);
                info.setBatchNo(outSourceCustomerTemp.getBatchNo());
                info.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                info.setUid(outSourceCustomerTemp.getUid());
                info.setCreatedBy(userModel.getRealName());
                info.setUpdatedBy(userModel.getRealName());
                info.setCreatedAt(new Date());
                info.setUpdatedAt(new Date());
                //联系人
                PlcPersonalContactExample personalContactExample = new PlcPersonalContactExample();
                personalContactExample.createCriteria().andCaseNumberEqualTo(outSourceCustomerTemp.getCaseNumber());
                List<PlcPersonalContact> personalContacts = plcPersonalContactMapper.selectByExample(personalContactExample);
                for (PlcPersonalContact personalContact:personalContacts) {
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"紧急联系人")){
                        info.setCloseName(personalContact.getContName());
                        info.setCloseMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"一般联系人")){
                        info.setCommonName(personalContact.getContName());
                        info.setCommonMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"本人(注册号码)")){
                        info.setMobile(personalContact.getContValue());
                    }
                }
                //专项用户
                info.setIsSpecialCustomer(collectionFeignClient.queryCustSpecialFlag(outSourceCustomerTemp.getUid()));
                //投诉点
                info.setComplainPoint(collectionFeignClient.queryCustComplainPoint(outSourceCustomerTemp.getUid()));
                //客户标签
                List<PlcCustSnapshotTags> tags = plcCustSnapshotTagsExtMapper.findByUidAndTime(outSourceCustomerTemp.getUid(), currentDay());
                info.setCustTags(!CollectionUtils.isEmpty(tags)  ? tags.get(0).getCustTags() : null);
                List<PlcOutSourceFtpOrderInfo> orderInfoList = new ArrayList<>();
                List<OutsourceFtpOrderInfoResp> orderInfoRespList = caseInfoForOutsource.getOrderInfoList();
                if(org.apache.commons.collections.CollectionUtils.isNotEmpty(orderInfoRespList)){
                    orderInfoRespList.forEach(resp -> {
                        try {
                            PlcOutSourceFtpOrderInfo outSourceOrderInfo = new PlcOutSourceFtpOrderInfo();
                            BeanUtils.copyProperties(resp,outSourceOrderInfo);
                            outSourceOrderInfo.setBatchNo(outSourceCustomerTemp.getBatchNo());
                            outSourceOrderInfo.setUid(outSourceCustomerTemp.getUid());
                            outSourceOrderInfo.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                            outSourceOrderInfo.setDeletedFlag(0);
                            outSourceOrderInfo.setIsDelevery("1");
                            outSourceOrderInfo.setCreatedAt(new Date());
                            outSourceOrderInfo.setUpdatedAt(new Date());
                            orderInfoList.add(outSourceOrderInfo);
                        } catch (Exception e) {
                            logger.error("处理委外订单数据异常",e);
                        }
                    });
                    if(!org.apache.commons.collections.CollectionUtils.isEmpty(orderInfoList)) {
                        plcOutSourceFtpOrderInfoExtMapper.batchInsert(orderInfoList);
                    }
                }
                customerInfoList.add(info);
            }
        } catch (Exception e) {
            logger.error("处理委外客户订单数据异常",e);
        }
        if(!org.apache.commons.collections.CollectionUtils.isEmpty(customerInfoList)){
            plcOutSourceFtpCustomerInfoExtMapper.batchInsert(customerInfoList);
        }

    }

    private  Date currentDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }
}
