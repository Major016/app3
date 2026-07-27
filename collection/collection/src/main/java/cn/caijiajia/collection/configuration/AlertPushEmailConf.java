package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.assertj.core.util.Lists;

import java.util.List;

/**
 *
 * @author changyong
 * @date 2020/3/30 | 2:46 PM
 *
 * @Description: 
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AlertPushEmailConf {

    private String senderAccount;
    private String senderPwd;

    // 日批报告结果推送的邮箱
    private List<String> dailyRevEmails = Lists.newArrayList();

    // 邮箱服务器地址和端口
    private String host;
    private String port;


}
