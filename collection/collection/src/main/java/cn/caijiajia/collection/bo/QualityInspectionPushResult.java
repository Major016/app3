package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/9/12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityInspectionPushResult {
    /**
     * 上传明细总记录数
     */
    private int qaRecordAllNum;

    /**
     * 上传成功数
     */
    private int qaRecordUploadedNum;

    /**
     * 下载失败数
     */
    private int qaRecordDownloadErrorNum;

    /**
     * 上传失败数
     */
    private int qaRecordUploadFailNum;

    /**
     * 需要上传的录音记录数
     */
    private int recordNum;
}

