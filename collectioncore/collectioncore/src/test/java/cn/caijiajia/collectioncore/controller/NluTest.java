package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.accountbalance.common.util.MD5Util;
import cn.caijiajia.collectioncore.Application;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.IOException;
import java.util.Date;

import static org.junit.Assert.assertNull;

/**
 * @author liuxiang2640
 * @date 2024/3/15
 * description: NluTest 测试本地化nlu问答接口
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@ActiveProfiles("local")
@Slf4j
@Ignore
public class NluTest {

    //该nlu暴露出来的接口在172.19.10.16虚拟机上
    private final String sit_nlu_url="http://172.19.10.16:8880/v2/nlu/recog/cn_common";
    private final String sit_secret="40ff7ebfb952b623149688eac84cc68b";
    private final String sit_appkey="4c5d548a";

    @Test
    public void testNlu() {
        String currentTime= DateFormatUtils.format(new Date(),"yyyy-MM-dd HH:mm:ss");
        String sign= MD5Util.getMD5Value(currentTime+sit_secret);
        OkHttpClient client = new OkHttpClient();
        MediaType mediaType = MediaType.parse("application/json;charset=utf-8");
        RequestBody requestBody = RequestBody.create(mediaType,"我要还款");
        Request request = new Request.Builder()
                .url(sit_nlu_url)
                .post(requestBody)
                .header("x-sdk-version","8.0")
                .header("x-app-key",sit_appkey)
                .header("x-udid","101:1234567890")
                .header("x-request-date",currentTime)
                .header("x-task-config","task=recognise,robotid=08Xjjq")
                .header("x-session-key",sign)
                .build();
        Call call = client.newCall(request);
        Assert.assertNotNull(call);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                log.info ("onFailure: ",e);
            }
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                log.info ("onResponse: "+response.body().string());
            }
        });

    }
}
