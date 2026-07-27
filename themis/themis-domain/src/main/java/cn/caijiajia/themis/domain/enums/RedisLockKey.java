package cn.caijiajia.themis.domain.enums;

import cn.caijiajia.themis.domain.constant.Constants;
import lombok.Getter;

/**
 * RedisLockKey
 *
 * @author shijianpeng
 */
@Getter
public enum


RedisLockKey {
    /**
     * Redis Lock
     */
    LAW_CASE_INFO_IMPORT_JOB(Constants.THEMIS + "_LAW_CASE_INFO_IMPORT_JOB_LOCK", "法诉案件信息导入Job"),
    /**
     * Law repay info import job redis lock key.
     */
    LAW_REPAY_INFO_IMPORT_JOB(Constants.THEMIS + "_LAW_REPAY_INFO_IMPORT_JOB_LOCK", "法诉还款信息导入Job"),
    /**
     * Law evidence info import job redis lock key.
     */
    LAW_EVIDENCE_INFO_IMPORT_JOB(Constants.THEMIS + "_LAW_EVIDENCE_INFO_IMPORT_JOB_LOCK", "法诉证据导入Job"),
    /**
     * Law batch generation job redis lock key.
     */
    LAW_BATCH_GENERATION_JOB(Constants.THEMIS + "_LAW_BATCH_GENERATION_JOB_LOCK", "法诉案件批次生成Job"),
    /**
     * Law auto recycle job redis lock key.
     */
    LAW_AUTO_RECYCLE_JOB(Constants.THEMIS + "_LAW_AUTO_RECYCLE_JOB_LOCK", "法诉自动回收Job"),
    /**
     * Law batch entrust redis lock key.
     */
    LAW_BATCH_ENTRUST(Constants.THEMIS + "_LAW_BATCH_ENTRUST_LOCK", "法诉委案"),
    /**
     * Law batch entrust tag callback redis lock key.
     */
    LAW_BATCH_ENTRUST_TAG_CALLBACK(Constants.THEMIS + "_LAW_BATCH_ENTRUST_TAG_CALLBACK_LOCK", "法诉委案打标回调"),
    /**
     * Law case recycle redis lock key.
     */
    LAW_CASE_RECYCLE(Constants.THEMIS + "_LAW_CASE_RECYCLE_LOCK", "法诉案件回收"),
    /**
     * Law batch recycle redis lock key.
     */
    LAW_BATCH_RECYCLE(Constants.THEMIS + "_LAW_BATCH_RECYCLE_LOCK", "法诉批次回收"),
    /**
     * Law case leave redis lock key.
     */
    LAW_CASE_LEAVE(Constants.THEMIS + "_LAW_CASE_LEAVE_LOCK", "法诉留案"),
    /**
     * Law case manual sms redis lock key.
     */
    LAW_CASE_MANUAL_SMS(Constants.THEMIS + "_LAW_CASE_MANUAL_SMS_LOCK", "法诉批量发送短信"),
    /**
     * Law supplement evidence upload redis lock key.
     */
    LAW_SUPPLEMENT_EVIDENCE_UPLOAD(Constants.THEMIS + "_LAW_SUPPLEMENT_EVIDENCE_UPLOAD_LOCK", "法诉补充证据上传审批"),
    /**
     * 法诉批次生成Oss文件操作锁
     */
    LAW_BATCH_OSS_PUSH(Constants.THEMIS + "LAW_BATCH_OSS_PUSH_LOCK", "法诉批次生成Oss文件操作锁"),
    /**
     * 法诉案件分配
     */
    LAW_CASE_ALLOT(Constants.THEMIS + "LAW_CASE_ALLOT_LOCK", "法诉案件分配操作锁"),
    /**
     * Case tag compensate job redis lock key.
     */
    CASE_TAG_COMPENSATE_JOB(Constants.THEMIS + "_CASE_TAG_COMPENSATE_JOB_LOCK", "打标异常补偿Job"),
    /**
     * Asset case info import job redis lock key.
     */
    ASSET_CASE_INFO_IMPORT_JOB(Constants.THEMIS + "_ASSET_CASE_INFO_IMPORT_JOB_LOCK", "资处案件信息导入Job"),
    /**
     * Asset repay info import job redis lock key.
     */
    ASSET_REPAY_INFO_IMPORT_JOB(Constants.THEMIS + "_ASSET_REPAY_INFO_IMPORT_JOB_LOCK", "资处还款信息导入Job"),
    /**
     * Asset evidence info import job redis lock key.
     */
    ASSET_EVIDENCE_INFO_IMPORT_JOB(Constants.THEMIS + "_ASSET_EVIDENCE_INFO_IMPORT_JOB_LOCK", "资处证据导入Job"),
    /**
     * Asset batch generation job redis lock key.
     */
    ASSET_BATCH_GENERATION_JOB(Constants.THEMIS + "_ASSET_BATCH_GENERATION_JOB_LOCK", "资处案件批次生成Job"),
    /**
     * 调解案件留案
     */
    MED_CASE_INFO_LEAVE(Constants.THEMIS + "_MED_CASE_INFO_LEAVE_LOCK", "调解案件留案"),
    /**
     * Med case info close redis lock key.
     */
    MED_CASE_INFO_CLOSE(Constants.THEMIS + "_MED_CASE_INFO_CLOSE_LOCK", "调解案件结案"),
    /**
     * Med overdue job redis lock key.
     */
    MED_OVERDUE_JOB(Constants.THEMIS + "_MED_OVERDUE_JOB_LOCK", "调解案件过期Job"),
    /**
     * Asset update dp batch no redis lock redis lock key.
     */
    ASSET_UPDATE_DP_BATCH_NO_REDIS_LOCK(Constants.THEMIS + "ASSET_UPDATE_DP_BATCH_NO_REDIS_LOCK", "资处批次号更新Redis数据锁"),
    /**
     * Asset batch sftp push redis lock key.
     */
    ASSET_BATCH_SFTP_PUSH(Constants.THEMIS + "ASSET_BATCH_SFTP_PUSH_LOCK", "资处批次生成Sftp文件操作锁"),
    /**
     * Asset batch debt contract push redis lock key.
     */
    ASSET_BATCH_DEBT_CONTRACT_PUSH(Constants.THEMIS + "ASSET_BATCH_DEBT_CONTRACT_LOCK", "资处批次生成债转协议文件操作锁"),
    /**
     * Asset batch packet applying redis lock key.
     */
    ASSET_BATCH_PACKET_APPLYING(Constants.THEMIS + "ASSET_BATCH_PACKET_APPLYING_LOCK", "资产包封包审批发起操作锁"),
    /**
     * Asset batch packet redis lock key.
     */
    ASSET_BATCH_PACKET(Constants.THEMIS + "ASSET_BATCH_PACKET_LOCK", "资产包封包操作锁"),
    /**
     * Asset batch sold applying redis lock key.
     */
    ASSET_BATCH_SOLD_APPLYING(Constants.THEMIS + "ASSET_BATCH_SOLD_APPLYING_LOCK", "资产包出让审批发起操作锁"),
    /**
     * Asset case info packet redis lock key.
     */
    ASSET_CASE_INFO_PACKET(Constants.THEMIS + "ASSET_CASE_INFO_PACKET_LOCK", "资产封案件再封包操作锁"),
    ;

    private final String code;
    private final String desc;

    RedisLockKey(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
