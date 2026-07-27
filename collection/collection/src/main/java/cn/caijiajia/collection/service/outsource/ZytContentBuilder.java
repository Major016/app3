package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.collection.amque.domain.MtContact;
import cn.caijiajia.collection.amque.domain.MtContactExample;
import cn.caijiajia.collection.amque.domain.MtCustInfo;
import cn.caijiajia.collection.amque.mapper.MtContactMapper;
import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq.CaseBaseInfoListEntity.ContactVoListEntity;
import cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq.CaseBaseInfoListEntity.RateVoEntity;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Function;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.collection.common.req.ziyintong.ImportCaseReq.CaseBaseInfoListEntity;
import static cn.caijiajia.collection.constant.OutSourceChannelEnum.ZI_YI_TONG;

@Component
public class ZytContentBuilder extends AbstractOutSourceContentBuilder {

    @Autowired
    private MtContactMapper mtContactMapper;

    @Override
    public Pair<String, String> buildCollectionInfo(OutSourceCustomer sourceCustomer, OutSourceBatch sourceBatch, CustomerResp customerResp) {
        String uid = customerResp.getUid();
        MtCustInfo mtCustInfo = getMtCustInfoByUid(uid);
        Double amount = getTotalOrderAmountByUid(uid);
        List<MtContact> mtContactList = getMtContactList(sourceCustomer.getCustomerNo());

        CaseBaseInfoListEntity.CaseVoEntity caseVoEntity = CaseBaseInfoListEntity.CaseVoEntity.builder()
                .name(customerResp.getName())
                .idNo(customerResp.getIdentificationNo())
                .mobile(customerResp.getMobile())
                .loanInstitutions("bank")
                .amount(amount)
                .loanAmount(amount)
                .overdueDates(mtCustInfo.getExceedDay().longValue())
                .monthlyRepay(0.00)
                .overdueAmount(mtCustInfo.getDebtSum().doubleValue())
                .overdueStatus(Integer.parseInt(mtCustInfo.getExceedStatus()))
                .loanType("信贷")
                .delegateAmount(mtCustInfo.getTotalLoanAmount().doubleValue())
                .collectMethod("回收")
                .build();

        List<ContactVoListEntity> contactVoListEntities = Lists.transform(mtContactList,
                new Function<MtContact, ContactVoListEntity>() {
                    @Override
                    public ContactVoListEntity apply(MtContact input) {
                        return ContactVoListEntity.builder()
                                .name(input.getContactName())
                                .type("非直系电话")
                                .detail(input.getContactValue())
                                .remark(input.getRelation())
                                .build();
                    }
                });


        RateVoEntity rateVoEntity = RateVoEntity.builder()
                .commissionRateA(0.00)
                .platformRate(0.00)
                .startTime(new Date())
                .endTime(sourceBatch.getEndDate())
                .build();


        CaseBaseInfoListEntity entity = CaseBaseInfoListEntity.builder()
                .aCaseId(ZI_YI_TONG.genCaseCode(customerResp.getCustomerNo(), sourceBatch.getOutSourceBatchId()))
                .caseVo(caseVoEntity)
                .rateVo(rateVoEntity)
                .contactVoList(contactVoListEntities)
                .build();

        return Pair.of(JSON.toJSONString(entity), entity.getACaseId());
    }


    private List<MtContact> getMtContactList(String customerCode) {
        MtContactExample example = new MtContactExample();
        example.createCriteria().andCustNoEqualTo(customerCode);
        List<MtContact> mtContacts = mtContactMapper.selectByExample(example);
        mtContacts = removeDuplicateUser(mtContacts);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(mtContacts));
        return mtContacts;
    }

    private static ArrayList<MtContact> removeDuplicateUser(List<MtContact> mtContacts) {
        Set<MtContact> set = new TreeSet<MtContact>(new Comparator<MtContact>() {
            @Override
            public int compare(MtContact o1, MtContact o2) {
                //字符串,则按照asicc码升序排列
                return o1.getContactValue().compareTo(o2.getContactValue());
            }
        });
        set.addAll(mtContacts);
        return new ArrayList<MtContact>(set);
    }
}
