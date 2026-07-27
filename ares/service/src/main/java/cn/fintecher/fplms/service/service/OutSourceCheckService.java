package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.OutSourceBatchRecordTemp;
import cn.fintecher.fplms.entity.domain.OutSourceCustomerTemp;
import cn.fintecher.fplms.entity.domain.QOutSourceBatchRecordTemp;
import cn.fintecher.fplms.entity.domain.QOutSourceCustomerTemp;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.OutSourceBatchRecordTempRepository;
import cn.fintecher.fplms.service.repository.OutSourceCustomerTempRepository;
import cn.fintecher.fplms.service.utils.LocalDateUtils;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.IterableUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** 委外审核
 * @Author: chenyuhu
 * @Date: 2021/8/17 18:48
 * @Description:
 */
@Service
public class OutSourceCheckService {

    private static final Logger logger = LoggerFactory.getLogger(OutSourceCheckService.class);

    @Autowired
    private OutSourceBatchRecordTempRepository batchRecordTempRepository;

    @Autowired
    private OutSourceCustomerTempRepository customerTempRepository;

    @Autowired
    private OutSourceApproveService outSourceApproveService;

    @Autowired
    private CaseInfoRepository caseInfoRepository;
    /**
     * 委外分配审核
     * @param status 审批状态
     * @param applyNo 审批号
     * 注意多处调用
     */
    public void outSourceAllotCheck(ApplyStatus status, String applyNo, UserModel userModel){
        //根据申请号查出委外批次临时信息
        QOutSourceBatchRecordTemp batchRecordTemp = QOutSourceBatchRecordTemp.outSourceBatchRecordTemp;
        List<OutSourceBatchRecordTemp> recordTemps = IterableUtils.toList(batchRecordTempRepository.findAll(new BooleanBuilder(batchRecordTemp.applyNo.eq(applyNo))));
        if (recordTemps.isEmpty()){
            logger.error("未找到对应的委外批次,applyNo={}",applyNo);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"未找到对应的委外批次");
        }
        switch (status){
            //审核通过
            case PASS:
                outSourceApproveService.outSourceAllotApprove(applyNo,recordTemps,userModel);
                break;
            //审核拒绝
            case REJECT:
                outSourceApproveService.outSourceAllotReject(applyNo,recordTemps,userModel);
                break;
            default:
        }
    }
    /**
     * 委外申请仅当日有效，更新委外标识、清除临时数据
     * @param applyNo
     */
    public void approvalExpire(String applyNo){
        logger.info("委外审批自动过期，申请号:{},时间:{}",applyNo,LocalDateUtils.getDateStr());
        //根据申请号查出委外批次临时信息
        QOutSourceBatchRecordTemp batchRecordTemp = QOutSourceBatchRecordTemp.outSourceBatchRecordTemp;
        QOutSourceCustomerTemp customerTemp = QOutSourceCustomerTemp.outSourceCustomerTemp;
        List<OutSourceBatchRecordTemp> recordTemps = IterableUtils.toList(batchRecordTempRepository.findAll(new BooleanBuilder(batchRecordTemp.applyNo.eq(applyNo))));
        if (recordTemps.isEmpty()){
            return;
        }
        List<String> caseNumbers = new ArrayList<>();
        recordTemps.stream().forEach(recordTemp ->{
            //委外客户
            List<OutSourceCustomerTemp> customerTemps = IterableUtils.toList(customerTempRepository.findAll(new BooleanBuilder().and(customerTemp.batchNo.eq(recordTemp.getBatchNo()))));
            if (!customerTemps.isEmpty()){
                caseNumbers.addAll(customerTemps.stream().map(OutSourceCustomerTemp::getCaseNumber).collect(Collectors.toList())) ;
            }
        });
        caseInfoRepository.updatedOuterSign(0,caseNumbers);
        //清除临时数据
        batchRecordTempRepository.updatedTemApplyStatus(ApplyStatus.OVERDUE.toString(),applyNo);
        logger.info("完成委外审批自动过期的数据操作,申请号:{},时间:{}",applyNo,LocalDateUtils.getDateStr());
    }

}
