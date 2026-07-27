package cn.caijiajia.collection.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan.
 * @date 2021/3/10.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ELawyerLetterVo {

    /**
     * 电子律师函流水号
     */
    private String lawyerLetterSerial;

    /**
     * 电子律师函链接
     */
    private String lawyerLetterDownloadUrl;

    /**
     * 电子律师函发送短信时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date sendMsgTime;

    /**
     * 电子律师函查阅时间
     */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date openLawyerLetterFirstTime;

}
