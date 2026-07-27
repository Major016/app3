package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PlcCaseInfoRecordExt;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import cn.fintecher.fplms.service.repository.CaseInfoRecordExtRepository;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class CaseInfoRecordExtendService {

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private CaseInfoRecordExtRepository caseInfoRecordExtRepository;

    public void addOrUpdateExtend(String caseNumber, String caseRemark, UserModel userModel) {
        //备注正则表达
        boolean matches = caseRemark.matches("^.*\\d{7}.*$");
        if (matches){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不能包含连续7位及以上的阿拉伯数字");
        }
        Optional<CaseInfoRecord> caseInfoRecordOpt =
                caseInfoRecordRepository.findOne(QCaseInfoRecord.caseInfoRecord.caseInfo.caseNumber.eq(caseNumber));
        if (!caseInfoRecordOpt.isPresent()) {
            return;
        }
        CaseInfoRecord caseInfoRecord = caseInfoRecordOpt.get();
        PlcCaseInfoRecordExt caseInfoRecordExt = caseInfoRecordExtRepository.findFirstByCaseNumberOrderByCreatedAtDesc(caseNumber);
        //不存在 新增
        if(caseInfoRecordExt == null){
            caseInfoRecordExt = new PlcCaseInfoRecordExt();
            caseInfoRecordExt.setCaseInfoRecordId(caseInfoRecord.getId());
            caseInfoRecordExt.setCaseNumber(caseNumber);
            caseInfoRecordExt.setCaseRemark(caseRemark);
        }else {
            //存在 recordId一致 更新
            if(Objects.equals(caseInfoRecordExt.getCaseInfoRecordId(), caseInfoRecord.getId())){
                caseInfoRecordExt.setCaseRemark(caseRemark);
            }else {
                //存在 recordId不一致  删除新增
                caseInfoRecordExtRepository.deleteById(caseInfoRecordExt.getId());
                caseInfoRecordExt = new PlcCaseInfoRecordExt();
                caseInfoRecordExt.setCaseInfoRecordId(caseInfoRecord.getId());
                caseInfoRecordExt.setCaseNumber(caseNumber);
                caseInfoRecordExt.setCaseRemark(caseRemark);
            }
        }
        caseInfoRecordExtRepository.save(caseInfoRecordExt);
    }

    /**
     * 批量删除信息记录，根据记录ID列表进行删除。
     *
     * 此方法通过将记录ID列表分批处理，每批处理500个ID，以避免因一次性处理过多ID导致的性能问题。
     * 它首先检查ID列表是否为空，如果为空，则直接返回，不执行任何删除操作。
     * 对于非空的ID列表，它将列表分批，然后对每批ID调用删除操作。
     *
     * @param infoRecordIdList 信息记录ID列表，这些记录将被批量删除。
     */
    public void batchDeleteByRecordIds(List<Long> infoRecordIdList) {
        // 检查列表是否为空，如果为空，则不执行删除操作
        if (infoRecordIdList.isEmpty()) {
            //没有数据就跳出
            return;
        }
        // 将记录ID列表分批，每批包含500个ID
        List<List<Long>> recordIdLists = Lists.partition(infoRecordIdList, 500);
        // 对每批ID列表进行删除操作
        recordIdLists.forEach(list -> caseInfoRecordExtRepository.deleteByRecordIdList(list));
    }
}
