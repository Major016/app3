package cn.caijiajia.collectioncore.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * @author andone1024
 */
@Data
public class AiCallAssistRequest {

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial can not null")
    private String bizSerial;

    /**
     * 用户uid
     */
    @NotBlank(message = "uid can not null")
    private String uid;

    /**
     * 电话号码
     */
    @NotBlank(message = "phone can not null")
    private String phone;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 外呼时间
     */
    private String outBoundTime;

    /**
     * 外呼场景
     */
    private String outBoundScenes;

    /**
     * 扩展信息
     */
    private Map<String,Object> extendInfo;

    /**
     * 业务线code
     */
    private String bizCode;


}
