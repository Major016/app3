package cn.caijiajia.collectioncore.service.workphone.strategy;


public interface CompletionMsgRecordStrategy<T> {

    /**
     * 执行策略
     */
    void execute();

    /**
     * 补偿短信流水
     * @param t
     */
    void completion(T t);
}
