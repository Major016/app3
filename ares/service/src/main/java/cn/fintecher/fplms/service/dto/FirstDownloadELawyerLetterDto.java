package cn.fintecher.fplms.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 第一次下载电子律师函的BO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirstDownloadELawyerLetterDto {
    // 用户id
    private String uid;

    // 电子律师函流水号
    private String serial;

    // 发送时间
    private Date sendTime;

    // 下载时间
    private Date downloadTime;
}
