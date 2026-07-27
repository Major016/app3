package cn.caijiajia.themis.domain.enums;

import lombok.Getter;

/**
 * LogOperation
 *
 * @author shijianpeng
 */
@Getter
public enum LogOperation {
    /**
     * LogOperation
     */
    LOGIN_SUC("登录成功"),
    LOGOUT_SUC("登出成功"),
    LOGIN_EXPIRATION("登录失效,用户Id:userId"),
    CASE_EXPORT_ALL("全部案件池-案件导出"),
    CASE_EXPORT_MY("我的案件池-案件导出"),
    CASE_LAW_EVIDENCE_DOWNLOAD_ALL("全部案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_LAW_EVIDENCE_DOWNLOAD_MY("我的案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_LAW_EVIDENCE_DOWNLOAD_WAIT("待分配案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_LAW_EVIDENCE_VIEW_ALL("全部案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    CASE_LAW_EVIDENCE_VIEW_MY("我的案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    CASE_LAW_EVIDENCE_VIEW_WAIT("待分配案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    LAW_SUPPLEMENT_EVIDENCE_LIST_FILE_DOWNLOAD("补充证据-下载-文件Id:fileId"),
    LAW_SUPPLEMENT_EVIDENCE_DOWNLOAD_LIST_FILE_DOWNLOAD("补充证据下载-下载-文件Id:fileId"),
    CONTRACT_LIST_DOWNLOAD("协议管理-下载-协议编号:contractNo"),
    CONTRACT_LIST_VIEW("协议管理-查看-协议编号:contractNo"),
    LAW_PROGRESS_ATTACH_VIEW_ALL("全部案件池-案件详情页-案件进展附件-查看-文件Id:fileId"),
    LAW_PROGRESS_ATTACH_VIEW_MY("我的案件池-案件详情页-案件进展附件-查看-文件Id:fileId"),
    LAW_PROGRESS_ATTACH_VIEW_WAIT("待分配案件池-案件详情页-案件进展附件-查看-文件Id:fileId"),
    MED_EXPORT("调解案件池-案件导出"),
    MED_EXPORT_GET_CONTRACT("调解案件池-获取立案通知书"),
    ASSET_CASE_EXPORT_ALL("资处-全部案件池-案件导出"),
    ASSET_CASE_EXPORT_MY("资处-我的案件池-案件导出"),
    SFTP_PUSH_RECORD_VIEW_PASSWORD("综合管理-证据材料下载-批次材料-查看密码-批次:batchNo下记录Id:id"),
    CASE_ASSET_EVIDENCE_DOWNLOAD_ALL("全部案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_ASSET_EVIDENCE_DOWNLOAD_MY("我的案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_ASSET_EVIDENCE_DOWNLOAD_WAIT("待出让案件池-案件详情页-影像文件下载-订单号:orderNo-材料类型:fileType"),
    CASE_ASSET_EVIDENCE_VIEW_ALL("全部案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    CASE_ASSET_EVIDENCE_VIEW_MY("我的案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    CASE_ASSET_EVIDENCE_VIEW_WAIT("待出让案件池-案件详情页-影像文件查看-订单号:orderNo-材料类型:fileType"),
    REPAYMENT_EXPORT("法诉-还款流水-导出"),
    CONSULT_REPAYMENT_EXPORT("法诉-协商还款-导出"),
    ;


    private final String desc;

    LogOperation(String desc) {
        this.desc = desc;
    }

}

