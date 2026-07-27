package cn.caijiajia.collection.common.constant;

public enum CollectionTaskBatchStatusEnum {
    INIT,//新增
    UPLOADED,//上传完成
    UPDATE_CASE,//更新
    UPDATE_CASE_PART_TRADE, //部分还款
    STOP_CASE_BY_TRADE,//收款停催
    STOP_CASE_BY_OVERDUE,//过期停催
    STOP_CASE_BY_EXCEPTION,//异常停止
    STOP_CASE_BY_TRADE_NO_UPLOADED,//未上传停催
    STOP_CASE_BY_TRANSFER_TO_ARES,// 案件转给ares系统停催
}
