package cn.caijiajia.collection.service.outsource;

import cn.caijiajia.collection.amque.domain.MtCustInfo;
import cn.caijiajia.collection.amque.domain.MtCustInfoExample;
import cn.caijiajia.collection.amque.mapper.MtCustInfoMapper;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;

import cn.caijiajia.collection.dto.StagePlanResp;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loanutil.constant.ErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.base.Preconditions;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static cn.caijiajia.collection.util.CommonUtils.convertYuan;

public abstract class AbstractOutSourceContentBuilder {

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private MtCustInfoMapper mtCustInfoMapper;

    @Autowired
    protected Configs configs;


    public Pair<String, String> buildCollectionInfo(OutSourceCustomer sourceCustomer, OutSourceBatch sourceBatch, CustomerResp customerResp) {
        throw new CjjServerException(ErrorResponseConstants.METHOD_NOT_OVERIDE_CODE, ErrorResponseConstants.METHOD_NOT_OVERIDE_MESSAGE);
    }

    protected Double getTotalOrderAmountByUid(String uid) {
        List<StagePlanResp> userStagePlans = loanFeignDelegator.getStagePlanByUid(uid);


        Preconditions.checkArgument(CollectionUtils.isNotEmpty(userStagePlans));
        int sum = 0;
        for (StagePlanResp stagePlan : userStagePlans) {
            sum += stagePlan.getAmount();
        }
        return convertYuan(sum).doubleValue();
    }

    protected MtCustInfo getMtCustInfoByUid(String uid) {
        MtCustInfoExample example = new MtCustInfoExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause(" id desc ");
        List<MtCustInfo> mtCustInfos = mtCustInfoMapper.selectByExample(example);
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(mtCustInfos));
        return mtCustInfos.get(0);
    }

}
