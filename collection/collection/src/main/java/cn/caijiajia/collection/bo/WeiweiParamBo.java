package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: changyong
 * @Date: 2018/5/10 09:24
 * @Description: 委外配置，（贷后邦，资易通） ，在摩卡做配置信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WeiweiParamBo {

    //处理上传数据并发量
    private  Integer batchLimit;

    //处理上传数据并发线程数
    private  Integer threadNum;

    //资易通api配置 start
//    private  String ziyitongUrl;
    private String ziyitongApi;
    private  String ziyitongUsername;
    private  String ziyitongPassword;
    //资易通api配置 end

    //贷后邦api配置 start
//    private  String dhbUrl;
    private String dhbApi;
    private  String dhbPrivateKey;
    private  String dhbPublicKey;
    //贷后邦api配置 end

}
