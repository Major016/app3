package cn.caijiajia.aresplus.application.service.notary;

import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.NotaryShowPageEnum;
import cn.caijiajia.aresplus.dto.enums.NotarySourceEnum;
import cn.caijiajia.aresplus.dto.req.notary.NotaryApplyRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class NotaryHandle {

    @Autowired
    private NotaryService notaryService;


    @Transactional(rollbackFor = Exception.class)
    public void saveNotaryInfo(String businessNo, NotaryApplyRequest notaryApplyRequest){
        //保存订单信息
        notaryService.saveNotaryOrderInfo(businessNo, notaryApplyRequest.getOrderInfo());
        //保存还款计划
        if(CollectionUtils.isNotEmpty(notaryApplyRequest.getRepaymentList())){
            notaryService.saveNotaryRepayPlant(businessNo,notaryApplyRequest.getOrderInfo().getOrderNo(),notaryApplyRequest.getRepaymentList());
        }
        //保存时间线
        notaryService.saveNotaryTimeline(businessNo, NotarySourceEnum.SHUHE, Constants.NotaryTimeLineEvent.APPLY_EVENT,"",notaryApplyRequest.getOperId(), NotaryShowPageEnum.NO);
        //保存公证信息
        notaryService.saveNotaryInfo(businessNo,notaryApplyRequest.getOperId(),notaryApplyRequest,null);
    }

}
