package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.dto.FirstDownloadELawyerLetterDto;
import cn.fintecher.fplms.service.service.FirstDownloadELawyerLetterService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;

/**
 * 第一次下载电子律师函
 */
@Component
@Slf4j
public class FirstDownloadELawyerLetterListener implements MessageListener {

    @Autowired
    private FirstDownloadELawyerLetterService firstDownloadELawyerLetterService;


    /**
     * 第一次下载电子律师函
     * @param message Message
     */
    @Override
    public void onMessage(Message message) {

        String messageBody = new String(message.getBody(), Charset.defaultCharset() /*GlobalConstants.DEFAULT_CHARSET*/);
        log.info("第一次下载电子律师函消息：{}", messageBody);
        FirstDownloadELawyerLetterDto dto = JSONObject.parseObject(messageBody, FirstDownloadELawyerLetterDto.class);
        firstDownloadELawyerLetterService.mqSendNotice(dto);

    }
}
