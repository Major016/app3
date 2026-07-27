package cn.caijiajia.collectioncore.common.resp.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CycleUploadTextResp {

    //0成功
    private int code;

    /*
     * 错误信息，如果无措，其值为ok
     */
    private String message;

    /*
     * true 表示当前请求所有录音上传成功；false 表示当前请求至少有一条录音上传失败；
     */
    private boolean success;

    private String source_id;

    private UploadTextResp data;

    //异常时参数
    private String source;

    //异常时参数
    private String trace_id;
}
