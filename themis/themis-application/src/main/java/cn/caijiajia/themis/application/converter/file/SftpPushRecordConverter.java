package cn.caijiajia.themis.application.converter.file;

import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.enums.DownLoadWay;
import cn.caijiajia.themis.domain.enums.GenerateWay;
import cn.caijiajia.themis.domain.enums.SftpPushStatus;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordListResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.SftpPushRecord;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * SftpPushRecordConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SftpPushRecordConverter {

    /**
     * toSftpPushRecordListResp
     *
     * @param sftpPushRecord sftpPushRecord
     * @return SftpPushRecordListResp
     */
    SftpPushRecordListResp toSftpPushRecordListResp(SftpPushRecord sftpPushRecord);

    /**
     * toSftpPushRecordListRespAfter
     *
     * @param sftpPushRecord         sftpPushRecord
     * @param sftpPushRecordListResp sftpPushRecordListResp
     */
    @AfterMapping
    default void toSftpPushRecordListRespAfter(SftpPushRecord sftpPushRecord, @MappingTarget SftpPushRecordListResp sftpPushRecordListResp) {
        // 状态
        SftpPushStatus sftpPushStatus = SftpPushStatus.getByCode(sftpPushRecord.getStatus());
        if (Objects.nonNull(sftpPushStatus)) {
            sftpPushRecordListResp.setStatusDesc(sftpPushStatus.getDesc());
        }
        // 文件密码
        String filePassword = sftpPushRecord.getFilePassword();
        if (StringUtils.isNotBlank(filePassword)) {
            sftpPushRecordListResp.setFilePasswordEn(PrivacyUtil.replaceBetween(filePassword, 0, filePassword.length(), null));
        }
        // 生成方式
        GenerateWay generateWay = GenerateWay.getByCode(sftpPushRecord.getGenerateWay());
        if (Objects.nonNull(generateWay)) {
            sftpPushRecordListResp.setGenerateWayDesc(generateWay.getDesc());
        }
        // 下载方式
        DownLoadWay downloadWay = DownLoadWay.getByCode(sftpPushRecord.getDownloadWay());
        if (Objects.nonNull(downloadWay)) {
            sftpPushRecordListResp.setDownloadWayDesc(downloadWay.getDesc());
        }
        // 过期时间
        if (!DownLoadWay.isSupportGenerateUrl(sftpPushRecord.getDownloadWay())) {
            sftpPushRecordListResp.setOverdueTime(null);
        }
    }

}
