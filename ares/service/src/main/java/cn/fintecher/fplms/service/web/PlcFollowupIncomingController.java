package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseFollowupRecord;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcFollowupIncoming;
import cn.fintecher.fplms.entity.domain.QPersonalContact;
import cn.fintecher.fplms.entity.managentment.QConstantConfig;
import cn.fintecher.fplms.service.model.request.ModelRedAlertRequest;
import cn.fintecher.fplms.service.model.request.PlcFollowupIncomingRequest;
import cn.fintecher.fplms.service.repository.CaseFollowupRecordRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.PlcFollowupIncomingRepository;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * @Author tzl
 * @Date 2021/7/29 14:28
 * @Desc
 */
@RestController
@RequestMapping("/api/PlcFollowupIncomingController")
@Api(value = "呼入总结相关")
public class PlcFollowupIncomingController {
    @Autowired
    private PlcFollowupIncomingRepository plcFollowupRepository;

    @Autowired
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @ApiOperation(value = "呼入总结", notes = "呼入总结")
    @PutMapping(value = "/addplcincoming")
    public ResponseEntity<Void> modelRedAlert(@RequestBody PlcFollowupIncomingRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {

        PlcFollowupIncoming plcFollowupIncoming = new PlcFollowupIncoming();
        CaseFollowupRecord caseFollowupRecord=new CaseFollowupRecord();
        if (Objects.nonNull(request.getCaseNumber())){
            caseFollowupRecord.setCaseNumber(request.getCaseNumber());
            caseFollowupRecord.setContName(request.getContName());
            Optional<PersonalContact> one = personalContactRepository.findOne(QPersonalContact.personalContact.caseNumber.eq(request.getCaseNumber()).and(QPersonalContact.personalContact.contValue.eq(request.getTargetPhone())));
            String findcallid = plcCallRecordReposittory.findcallid(one.get().getContValue(),request.getCaseNumber());
            caseFollowupRecord.setCallId(findcallid);
            caseFollowupRecord.setRelationShip(one.get().getSocialRelation());
            //电话吗
            caseFollowupRecord.setPhoneCode(request.getPhoneCode());
            caseFollowupRecord.setFollowContent(request.getFollowContent());
            //操作人id
            caseFollowupRecord.setOperatorId(userModel.getUserId());
            //操作人姓名
            caseFollowupRecord.setOperatorRealName(userModel.getRealName());
            //创建时间
            caseFollowupRecord.setCreatedAt(new Date());
            //修改时间
            caseFollowupRecord.setUpdatedAt(new Date());
            caseFollowupRecordRepository.save(caseFollowupRecord);
        }
        plcFollowupIncoming.setTargetPhone(request.getTargetPhone());
        plcFollowupIncoming.setPhoneCode(request.getPhoneCode());
        plcFollowupIncoming.setFollowContent(request.getFollowContent());
        plcFollowupRepository.save(plcFollowupIncoming);
        return ResponseEntity.ok().build();
    }

}
