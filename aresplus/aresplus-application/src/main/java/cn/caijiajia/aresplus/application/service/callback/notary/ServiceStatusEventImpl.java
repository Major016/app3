package cn.caijiajia.aresplus.application.service.callback.notary;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.notary.NotaryService;
import cn.caijiajia.aresplus.application.utils.Zip4jUtil;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.model.NotaryServiceStatusCallbackReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @author admin
 */
@Service
@Slf4j
public class ServiceStatusEventImpl implements NotaryCallBackEvent{

    @Autowired
    private NotaryService notaryService;
    @Autowired
    private Configs configs;
    @Override
    public void deal(String messageBody){
        log.info("速猿公证业务状态回调messageBody:{}",messageBody);
        NotaryServiceStatusCallbackReq notarySignStatusCallbackReq = JSON.parseObject(messageBody, NotaryServiceStatusCallbackReq.class);
        log.info("速猿公证业务状态回调notarySignStatusCallbackReq:{}",JSON.toJSONString(notarySignStatusCallbackReq));
        notaryService.notaryCallBack(notarySignStatusCallbackReq);
     }

    public static String replaceDomainAndPort(String domain,String url){
        String url_bak = "";
        StringBuffer url1=null;
        if(url.indexOf("//") != -1 ){
            String[] splitTemp = url.split("//");
            url_bak = "http:"+"//"+domain;
            if(splitTemp.length >=1 && splitTemp[1].indexOf("/") != -1){
                String[] urlTemp2 = splitTemp[1].split("/");
                url1=new StringBuffer(url_bak);
                if(urlTemp2.length > 1){
                    for(int i = 1;i < urlTemp2.length; i++){
                        StringBuffer bf=new StringBuffer();
                        bf.append("/") ;
                        bf.append(urlTemp2[i]);
                        url1.append(bf);
                    }
                }
            }
        }
        return url1.toString();
    }
}
