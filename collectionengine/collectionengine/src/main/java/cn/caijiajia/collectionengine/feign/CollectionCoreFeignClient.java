package cn.caijiajia.collectionengine.feign;

import cn.caijiajia.collectionengine.dto.SendWorkPhoneMsgRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * collectioncore
 */
@FeignClient(value = "collectioncore", path = "collectioncore")
public interface CollectionCoreFeignClient {

    /**
     * 发送工作手机短信
     *
     * @param request 包含发送短信所需全部信息的请求体。@RequestBody注解表明该参数是请求体中的内容。
     *                SendWorkPhoneMsgRequest 类型应包含目标手机号、短信内容等必要字段。
     *
     * @return 该方法没有返回值，即void。发送操作的结果通常通过其他方式（如日志、回调）进行监控和处理。
     */
    @PostMapping("workphone/msg")
    void sendWorkPhoneMsg(@RequestBody SendWorkPhoneMsgRequest request);

}
