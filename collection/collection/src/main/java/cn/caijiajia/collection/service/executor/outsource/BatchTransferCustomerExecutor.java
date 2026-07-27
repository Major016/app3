package cn.caijiajia.collection.service.executor.outsource;

import cn.caijiajia.collection.amque.domain.TCustomer;
import cn.caijiajia.collection.amque.domain.TOutSourceCus;
import cn.caijiajia.collection.amque.domain.TOutSourceCusExample;
import cn.caijiajia.collection.amque.mapper.TCustomerMapper;
import cn.caijiajia.collection.amque.mapper.TOutSourceCusMapper;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.constant.OutSourceCustomerStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.constant.OutSourceChannelEnum;
import cn.caijiajia.collection.delegator.LoanDelegator;
import cn.caijiajia.collection.domain.OutSourceBatch;
import cn.caijiajia.collection.domain.OutSourceCustomer;
import cn.caijiajia.collection.domain.OutSourceCustomerExample;
import cn.caijiajia.collection.mapper.OutSourceCustomerMapper;
import cn.caijiajia.collection.service.outsource.AbstractOutSourceContentBuilder;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;

import static cn.caijiajia.collection.common.constant.DistributedLockConstant.TANSFER_OUTSOURCE_CUS_LOCK;

@Component
@Slf4j
public class BatchTransferCustomerExecutor extends BatchExecutor<TOutSourceCus, OutSourceBatch> {

    @Autowired
    private Configs configs;

    @Autowired
    private TOutSourceCusMapper tOutSourceCusMapper;

    @Autowired
    private LoanDelegator loanFeignDelegator;

    @Autowired
    private OutSourceCustomerMapper outSourceCustomerMapper;

    @Autowired
    private TCustomerMapper tCustomerMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    protected int getThreadNum() {
        return configs.getWeiweiParam().getThreadNum();
    }

    @Override
    public BatchData<TOutSourceCus, OutSourceBatch> getBatchData(BatchData<TOutSourceCus, OutSourceBatch> data) {
        List<TOutSourceCus> tOutSourceCuses = getTOutSourceCusList(data);
        data.setData(tOutSourceCuses);
        return data;
    }

    private List<TOutSourceCus> getTOutSourceCusList(BatchData<TOutSourceCus, OutSourceBatch> data) {
        Integer batchLimit = configs.getWeiweiParam().getBatchLimit();
        Long outSourceBatchId = data.getParam().getOutSourceBatchId();
        long lastId = getLastId(data);
        TOutSourceCusExample example = new TOutSourceCusExample();
        example.setOrderByClause("id ASC LIMIT " + batchLimit);
        example.createCriteria()
                .andOutSourceBatchIdEqualTo(outSourceBatchId)
                .andIdGreaterThan(lastId);
        return tOutSourceCusMapper.selectByExample(example);
    }

    private long getLastId(BatchData<TOutSourceCus, OutSourceBatch> data) {
        List<TOutSourceCus> tOutSourceCuses = data.getData();
        if (CollectionUtils.isNotEmpty(tOutSourceCuses)) {
            return tOutSourceCuses.get(tOutSourceCuses.size() - 1).getId();
        }
        return 0L;
    }

    @Override
    public void handle(TOutSourceCus cus, BatchData<TOutSourceCus, OutSourceBatch> batchData) throws Exception {
        Long outSourceBatchId = cus.getOutSourceBatchId();
        Long custId = cus.getCustId();
        String key = TANSFER_OUTSOURCE_CUS_LOCK + outSourceBatchId + custId;
        try {
            distributedLock.lock(key);
            String customerCode = getCustomerCodeByCustId(custId);
            CustomerResp customerResp = getCustomerByCustomerCode(customerCode);
            String uid = customerResp.getUid();
            if (isOutSourceCusTransfered(uid, outSourceBatchId)) {
                return;
            }
            OutSourceBatch sourceBatch = batchData.getParam();
            String outSourceUnit = sourceBatch.getOutSourceUnit();
            OutSourceCustomer outSourceCustomer = new OutSourceCustomer();
            outSourceCustomer.setBatchNo(sourceBatch.getBatchNo());
            outSourceCustomer.setOutSourceBatchId(outSourceBatchId);
            outSourceCustomer.setUid(uid);
            outSourceCustomer.setCustomerNo(customerCode);
            outSourceCustomer.setStatus(OutSourceCustomerStatusEnum.INIT.toString());
            outSourceCustomer.setOutSourceUnit(outSourceUnit);
            Pair<String, String> pair = getContentInfo(outSourceCustomer, sourceBatch, customerResp);
            outSourceCustomer.setContent(pair.getLeft());
            outSourceCustomer.setCaseCode(pair.getRight());
            outSourceCustomerMapper.insertSelective(outSourceCustomer);

        } catch (Exception e) {
            log.error(String.format(ErrorResponseConstants.COLLECTION_CONTENT_BUILD_ERROR_MESSAGE,
                    JSON.toJSONString(cus)), e);
            throw new CjjServerException(e);

        } finally {
            distributedLock.unlock(key);
        }
    }

    private Pair<String, String> getContentInfo(OutSourceCustomer sourceCustomer, OutSourceBatch sourceBatch, CustomerResp customerResp) {
        OutSourceChannelEnum channelEnum = OutSourceChannelEnum.valueOf(sourceCustomer.getOutSourceUnit());
        AbstractOutSourceContentBuilder contentBuilder = channelEnum.getOutSourceContentBuilder(applicationContext);
        return contentBuilder.buildCollectionInfo(sourceCustomer, sourceBatch, customerResp);
    }

    private boolean isOutSourceCusTransfered(String uid, Long outSourceBatchId) {
        OutSourceCustomerExample example = new OutSourceCustomerExample();
        example.createCriteria()
                .andOutSourceBatchIdEqualTo(outSourceBatchId)
                .andUidEqualTo(uid);
        List<OutSourceCustomer> outSourceCustomers = outSourceCustomerMapper.selectByExampleWithBLOBs(example);
        return CollectionUtils.isNotEmpty(outSourceCustomers);
    }

    private String getCustomerCodeByCustId(Long custId) {
        TCustomer tCustomer = tCustomerMapper.selectByPrimaryKey(custId);
        String customerCode = tCustomer.getCustomerCode();
        Preconditions.checkArgument(StringUtils.isNotBlank(customerCode));
        return customerCode;

    }

    private CustomerResp getCustomerByCustomerCode(String customerCode) {
        CustomerResp customerResp = loanFeignDelegator.getByCustomerNo(customerCode);
        Preconditions.checkNotNull(customerResp);
        return customerResp;
    }
}
