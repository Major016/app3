package cn.caijiajia.collection.common.constant;

/**
 * @author: tudou
 */

public enum QaDataPushStatusEnum {
    DOWNLOAD_ERROR, //下载失败
    DATA_MISSING_ERROR, // 数据异常缺失
    UPLOAD_FAIL, // 上传失败
    UPLOADED, //上传完成
    URL_MISSING; //录音地址为空
}
