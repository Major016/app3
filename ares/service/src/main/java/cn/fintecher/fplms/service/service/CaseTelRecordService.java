//package cn.fintecher.fplms.service.service;
//import cn.fintecher.fplms.common.model.UserModel;
//import cn.fintecher.fplms.entity.domain.CaseTelRecord;
//import cn.fintecher.fplms.service.model.request.CaseTelRecordAddRequest;
//import cn.fintecher.fplms.service.repository.CaseTelRecordRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.Date;
//
//@Service("CaseTelRecordService")
//public class CaseTelRecordService {
//
//    @Autowired
//    private CaseTelRecordRepository caseTelRecordRepository;
//
//
//
//    /**
//     * 电话总结
//     */
//
//    public void saveSummary(CaseTelRecordAddRequest request, UserModel userModel){
//
//
//        CaseTelRecord caseTelRecord=new CaseTelRecord();
//        //操作人id
//        caseTelRecord.setOperatorId(userModel.getUserId());
//        //操作人姓名
//        caseTelRecord.setOperatorRealName(userModel.getRealName());
//        //呼叫类型
//        caseTelRecord.setCallType(request.getCallType());
//        //案件id
//        caseTelRecord.setCaseId(request.getCaseId());
//        //承诺还款时间
//        caseTelRecord.setCheckTime(request.getCheckTime());
//        //公司code
//        caseTelRecord.setCompanyCode(userModel.getCompanyCode());
//        //客户类型
//        caseTelRecord.setCustType(request.getCustType());
//        //客户姓名
//        caseTelRecord.setPersonalName(request.getTargetName());
//        //电话码
//        caseTelRecord.setPhoneStatus(request.getPhoneStatus());
//        //承诺还款金额
//        caseTelRecord.setPromiseAmt(request.getPromiseAmt());
//        //与客户关系
//        caseTelRecord.setRelationship(request.getRelationship());
//        //行动备注
//        caseTelRecord.setRemark(request.getFollowContent());
//        //客户号码
//        caseTelRecord.setTargetPhone(request.getTargetPhone());
//        caseTelRecordRepository.save(caseTelRecord);
//    }
//}
