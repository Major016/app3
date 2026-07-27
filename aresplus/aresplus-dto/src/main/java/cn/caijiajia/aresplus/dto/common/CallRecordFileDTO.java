package cn.caijiajia.aresplus.dto.common;

import lombok.Data;

import java.io.Serializable;

/**
 * CallRecordFileDTO
 *
 * @author qiumingli
 */
@Data
public class CallRecordFileDTO implements Serializable {
    private static final long serialVersionUID = -9221001454841695668L;
    /**
     * 录音文件地址
     */
    private String recordFileUrl;
    /**
     * 通话类型
     */
    private String callType;
    /**
     * 话务供应商
     */
    private String telService;
}
