package cn.caijiajia.collectioncore.service.workphone.strategy;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallRecordQueryReq;

public interface CompletionCallRecordStrategy<T> {


    /**
     * 执行策略
     */
    void execute(String executeData);

    /**
     * 补偿电话流水
     * @param t
     */
    void completion(T t);

}
