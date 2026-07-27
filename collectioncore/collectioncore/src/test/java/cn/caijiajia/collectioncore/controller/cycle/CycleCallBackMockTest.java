package cn.caijiajia.collectioncore.controller.cycle;

import cn.caijiajia.collectioncore.Application;
import lombok.extern.slf4j.Slf4j;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author liuxiang2640
 * @date 2022/4/7
 * description: CycleCallBackTest
 */
@SpringBootTest(classes = Application.class)
@RunWith(SpringJUnit4ClassRunner.class)
@Slf4j
@Ignore
public class CycleCallBackMockTest {
   /* @Autowired
    private CycleQualityDoneCallBackHandler cycleAiCallBackHandler;
    @Autowired
    private CycleManualCallBackHandler cycleManualCallBackHandler;
    @Autowired
    private QualityCallbackService qualityCallbackService;
    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;
    @SpyBean
    private InvokeCycleClient invokeCycleClient;

    //ASR接口mock数据
    private String asrResultMockData="{\n" +
            "  \"code\": 0,\n" +
            "  \"data\": [\n" +
            "    {\n" +
            "      \"code\": 0,\n" +
            "      \"message\": \"ok\",\n" +
            "      \"segments\": [\n" +
            "        {\n" +
            "          \"begin_time\": 0,\n" +
            "          \"channel_id\": 0,\n" +
            "          \"conversation_id\": \"6253fecf0dedbe0001ccaf7a\",\n" +
            "          \"end_time\": 1050,\n" +
            "          \"id\": \"625416170dedbe0001ccb0b9\",\n" +
            "          \"loudness\": -23.897765095289625,\n" +
            "          \"prob\": 0.8053814454292128,\n" +
            "          \"segment_id\": \"625416170dedbe0001ccb0b9\",\n" +
            "          \"speaker_type\": \"c\",\n" +
            "          \"text\": \"喂。\",\n" +
            "          \"transcript_id\": \"625416170dedbe0001ccb0b8\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"begin_time\": 1050,\n" +
            "          \"channel_id\": 1,\n" +
            "          \"conversation_id\": \"6253fecf0dedbe0001ccaf7a\",\n" +
            "          \"end_time\": 14599,\n" +
            "          \"id\": \"625416170dedbe0001ccb0ba\",\n" +
            "          \"loudness\": -28.232924280075217,\n" +
            "          \"prob\": 0.95902173552685,\n" +
            "          \"segment_id\": \"625416170dedbe0001ccb0ba\",\n" +
            "          \"speaker_type\": \"s\",\n" +
            "          \"text\": \"唉喂唉孩⼦爸爸您好\",\n" +
            "          \"transcript_id\": \"625416170dedbe0001ccb0b8\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"begin_time\": 15409,\n" +
            "          \"channel_id\": 0,\n" +
            "          \"conversation_id\": \"6253fecf0dedbe0001ccaf7a\",\n" +
            "          \"end_time\": 20449,\n" +
            "          \"id\": \"625416170dedbe0001ccb0bb\",\n" +
            "          \"loudness\": -24.040091290666076,\n" +
            "          \"prob\": 0.8718085927203314,\n" +
            "          \"segment_id\": \"625416170dedbe0001ccb0bb\",\n" +
            "          \"speaker_type\": \"c\",\n" +
            "          \"text\": \"唉我现在没法听电话，联系孩⼦妈妈吧。\",\n" +
            "          \"transcript_id\": \"625416170dedbe0001ccb0b8\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"source_id\": \"CALL-AC001\",\n" +
            "      \"success\": true\n" +
            "    }\n" +
            "  ],\n" +
            "  \"message\": \"ok\",\n" +
            "  \"success\": true\n" +
            "}";

    //质检结果接口mock数据
    private String qualityResultMockData="{\n" +
            "  \"code\": 0,\n" +
            "  \"data\": {\n" +
            "    \"bad_entities\": [    {\n" +
            "      \"evidence\": \"再不还钱就打你\",\n" +
            "      \"name\": \"暴力催收\",\n" +
            "      \"score\": 0,\n" +
            "      \"start_time\": \"2019-07-12 10:53:42\"\n" +
            "    }],\n" +
            "    \"entities\": [\n" +
            "      {\n" +
            "        \"evidence\": \"⼴发银⾏贷款平台，有没有\",\n" +
            "        \"name\": \"询问可联信息\",\n" +
            "        \"score\": 0,\n" +
            "        \"start_time\": \"2019-07-12 10:53:42\"\n" +
            "      }\n" +
            "    ],\n" +
            "    \"good_entities\": [\n" +
            "      {\n" +
            "        \"evidence\": \"对吧，那我跟你讲的，我现在问你，杨松他这边什么时候把这个上⾯的⽋款处理好，如果不处理的，让他本⼈⾃⼰打个电话跟我说⼀下好吧，我该报的报上去，到时候的 话，银⾏会起诉\",\n" +
            "        \"name\": \"信⽤维护\",\n" +
            "        \"score\": 0,\n" +
            "        \"start_time\": \"2019-07-12 10:52:42\"\n" +
            "      }\n" +
            "    ],\n" +
            "    \"complex_entities\": [\n" +
            "      {\n" +
            "        \"name\": \"停电问题处理不当\",\n" +
            "        \"qualified\": \"false\",\n" +
            "        \"score\": -10,\n" +
            "        \"scene\": [\n" +
            "          {\n" +
            "            \"type\": \"1\",\n" +
            "            \"value\": \"你好，我家⾥停电了\",\n" +
            "            \"name\": \"提及停电\",\n" +
            "            \"hit\": \"ture\",\n" +
            "            \"start_time\": \"2019-07-12 10:53:42\"\n" +
            "          }\n" +
            "        ],\n" +
            "        \"rule\": [\n" +
            "          {\n" +
            "            \"type\": \"1\",\n" +
            "            \"value\": \"那您这边的⼿机号是？\",\n" +
            "            \"name\": \"核实联系⽅式\",\n" +
            "            \"hit\": \"ture\",\n" +
            "            \"start_time\": \"2019-07-12 10:53:42\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"type\": \"1\",\n" +
            "            \"value\": \"⿇烦您查看⼀下电闸是否有拉下来\",\n" +
            "            \"name\": \"核实是否拉电闸\",\n" +
            "            \"hit\": \"ture\",\n" +
            "            \"start_time\": \"2019-07-12 10:53:42\"\n" +
            "          },\n" +
            "          {\n" +
            "            \"type\": \"1\",\n" +
            "            \"value\": \"\",\n" +
            "            \"name\": \"核实隔壁是否有电\",\n" +
            "            \"hit\": \"false\",\n" +
            "            \"start_time\": \"\"\n" +
            "          }\n" +
            "        ]\n" +
            "      }\n" +
            "    ],\n" +
            "    \"length\": 201816,\n" +
            "    \"notes\": [\n" +
            "      {\n" +
            "        \"staff_id\": \"\",\n" +
            "        \"staff_name\": \"test\",\n" +
            "        \"text\": \"test001\",\n" +
            "        \"time\": \"2019-07-25 15:53:40\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"staff_id\": \"admin\",\n" +
            "        \"staff_name\": \"admin\",\n" +
            "        \"text\": \"问的⽅式很好，很详细，⼜不让⼈感觉很突兀，就是特别的好，凑够10 0字好不好，好不好阿斯利康⾦发科技⼤楼附近阿克琉斯的卷发就到了饭卡就是卡德罗夫将阿克索德激发 就是\",\n" +
            "        \"time\": \"2019-07-26 14:12:01\"\n" +
            "      }\n" +
            "    ],\n" +
            "    \"qualified\": true,\n" +
            "    \"score\": 0,\n" +
            "    \"source_id\": \"5d27f5a5f907550001501d18\",\n" +
            "    \"staff_id\": \"002\",\n" +
            "    \"staff_name\": \"诸葛亮\",\n" +
            "    \"start_time\": \"2019-07-12 10:51:17\",\n" +
            "    \"verified\": true,\n" +
            "    \"verified_staff\": \"admin\",\n" +
            "    \"verified_staff_id\": \"admin\",\n" +
            "    \"verified_time\": \"2019-07-29 13:39:11\"\n" +
            "  },\n" +
            "  \"success\": true\n" +
            "}\n";

    //初始化mock注入
    @Before
    public void initMock() {
        ReflectionTestUtils.setField(qualityCallbackService, "invokeCycleClient", invokeCycleClient);
        ReflectionTestUtils.setField(cycleAiCallBackHandler, "qualityCallbackService", qualityCallbackService);
        ReflectionTestUtils.setField(cycleManualCallBackHandler, "qualityCallbackService", qualityCallbackService);
    }

    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：是
     * 6：查询质检结果成功：是
     *//*
    @Test
    public void callbackAudioOverallProcessTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);

        CycleAsrResultResp mockAsrData= JSONObject.parseObject(asrResultMockData,CycleAsrResultResp.class);
        QualityResultTotal mockQualityResultData= JSONObject.parseObject(qualityResultMockData, QualityResultTotal.class);
        mockAsrData.getData().get(0).setSourceId(sourceId);
        mockQualityResultData.getData().setSourceId(sourceId);

        Mockito.doReturn(mockAsrData).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(mockQualityResultData).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }
    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：文本
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：不涉及
     * 6：查询质检结果成功：是
     *//*
    @Test
    public void callbackTextOverallProcessTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.TEXT);

        CycleAsrResultResp mockAsrData= JSONObject.parseObject(asrResultMockData,CycleAsrResultResp.class);
        QualityResultTotal mockQualityResultData= JSONObject.parseObject(qualityResultMockData, QualityResultTotal.class);
        mockAsrData.getData().get(0).setSourceId(sourceId);
        mockQualityResultData.getData().setSourceId(sourceId);

        //Mockito.doReturn(mockAsrData).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(mockQualityResultData).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }

    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：失败
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：不涉及
     * 6：查询质检结果成功：不涉及
     *//*
    @Test
    public void parseAudioFailTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);
        JSONObject jsonObject = simulationAiCallReq(9999,false, sourceId, "录音文件格式不正确");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));

    }
    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：文本
     * 3：回调请求参数文件解析状态：失败
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：不涉及
     * 6：查询质检结果成功：不涉及
     *//*
    @Test
    public void parseTextFailTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.TEXT);
        JSONObject jsonObject = simulationAiCallReq(9999,false, sourceId, "录音文件格式不正确");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));

    }



    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：否
     * 6：查询质检结果成功：是
     *//*
    @Test
    public void asrResultInvokeExceptionTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);

        QualityResultTotal mockQualityResultData= JSONObject.parseObject(qualityResultMockData, QualityResultTotal.class);
        mockQualityResultData.getData().setSourceId(sourceId);

        Mockito.doReturn(null).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(mockQualityResultData).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));

    }

    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：是
     * 6：查询质检结果成功：否
     *//*
    @Test
    public void qualityResultInvokeExceptionTest() {

        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);

        CycleAsrResultResp mockAsrData= JSONObject.parseObject(asrResultMockData,CycleAsrResultResp.class);
        mockAsrData.getData().get(0).setSourceId(sourceId);

        Mockito.doReturn(mockAsrData).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(null).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));



    }

    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：否
     * 6：查询质检结果成功：否
     *//*
    @Test
//    @Ignore
    public void asrResultAndQualityResultInvokeExceptionTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);
        Mockito.doReturn(null).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(null).when(invokeCycleClient).qualityResultInfoInvoke(anyString());
        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));

    }



    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：MANUAL
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：是
     * 5：查询ASR结果成功：是
     * 6：查询质检结果成功：是
     *//*
    @Test
    public void manualMockReturnDataTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        log.info("manualMockReturnDataTest-sourceId:{}",sourceId);
        initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);

        CycleAsrResultResp mockAsrData= JSONObject.parseObject(asrResultMockData,CycleAsrResultResp.class);
        QualityResultTotal mockQualityResultData= JSONObject.parseObject(qualityResultMockData, QualityResultTotal.class);
        mockAsrData.getData().get(0).setSourceId(sourceId);
        mockQualityResultData.getData().setSourceId(sourceId).setVerifiedStaffId("110110").setVerifiedStaff("王五");

        Mockito.doReturn(mockAsrData).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(mockQualityResultData).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        //初始化AI回调
        JSONObject jsonObjectOfAi = simulationAiCallReq(10000,true, sourceId, "ok");
        cycleAiCallBackHandler.callBack(jsonObjectOfAi.toJSONString());

        ResultDto<Object> resultDto = cycleManualCallBackHandler.callBack(simulationManualCallReq(sourceId).toString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));

    }


    *//**
     * 模拟循环回调，
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：否
     * 5：查询ASR结果成功：是
     * 6：查询质检结果成功：是
     *//*
    @Test
    public void noPushOrderTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        log.info("noPushOrderTest,sourceId:{}",sourceId);
        //initPushOrder(sourceId,QualityDataTypeEnum.AUDIO);

        CycleAsrResultResp mockAsrData= JSONObject.parseObject(asrResultMockData,CycleAsrResultResp.class);
        QualityResultTotal mockQualityResultData= JSONObject.parseObject(qualityResultMockData, QualityResultTotal.class);
        mockAsrData.getData().get(0).setSourceId(sourceId);
        mockQualityResultData.getData().setSourceId(sourceId);

        Mockito.doReturn(mockAsrData).when(invokeCycleClient).asrResultInvoke(anyString());
        Mockito.doReturn(mockQualityResultData).when(invokeCycleClient).qualityResultInfoInvoke(anyString());

        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }

    *//**
     * 模拟循环回调，真实调用循环接口
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：否
     * 5：查询ASR结果成功：未知
     * 6：查询质检结果成功：未知
     *//*
    @Test
    public void invokeCycleTest() {
        String sourceId="700012899";
        log.info("invokeCycleTest,sourceId:{}",sourceId);
        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }
    *//**
     * 模拟循环回调，真实调用循环接口
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：录音
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：否
     * 5：查询ASR结果成功：未知
     * 6：查询质检结果成功：未知
     *//*
    @Test
    public void invokeCycleTest2() {
        String sourceId="etwad12354534";
        log.info("invokeCycleTest,sourceId:{}",sourceId);
        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }
    *//**
     * 模拟循环回调，真实调用循环接口
     * 条件
     * 1：回调类型：AI
     * 2：文件类型：未知
     * 3：回调请求参数文件解析状态：成功
     * 4：本地推送记录存在：否
     * 5：查询ASR结果成功：未知
     * 6：查询质检结果成功：未知
     *//*
    @Test
    public void invokeCycleAnyReqTest() {
        String sourceId = String.valueOf(new Random().nextInt(1000)+new Random().nextInt(1000));
        log.info("invokeCycleAnyReqTest,sourceId:{}",sourceId);
        JSONObject jsonObject = simulationAiCallReq(10000,true, sourceId, "ok");
        ResultDto<Object> resultDto = cycleAiCallBackHandler.callBack(jsonObject.toJSONString());
        Assert.isTrue(Objects.equals(resultDto.getCode(), ResultDto.CODE_SUCCESS));


    }






    private JSONObject simulationAiCallReq(int code, boolean status, String sourceId, String message) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code);
        jsonObject.put("status",status);
        jsonObject.put("source_id", sourceId);
        jsonObject.put("update_time", "2022-03-13 12:00:00");
        jsonObject.put("message",message);
        return jsonObject;
    }
    private JSONObject simulationManualCallReq(String sourceId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("staff_id", "循环的人工复检人007");
        jsonObject.put("staff_name","循环的人工复检人小明");
        jsonObject.put("source_id", sourceId);
        jsonObject.put("verify_time", "2022-03-19 12:00:00");
        return jsonObject;
    }

    private void initPushOrder(String sourceId,QualityDataTypeEnum qualityDataTypeEnum) {
        String bizSerial=UUID.randomUUID().toString();
        String qualityDataId=UUID.randomUUID().toString();
        String taskId=UUID.randomUUID().toString().substring(0,10);
        PushQualityOrder pushQualityOrder = PushQualityOrder.builder()
                .actionSerial(sourceId)
                .uid("666666")
                .bizSerial(bizSerial)
                .session("100000")
                .qualityDataId(qualityDataId)
                .dataType(qualityDataTypeEnum.getCode())
                .priority(4)
                .session("test")
                .taskId(taskId)
                .qualityDataSource("workphone")
                .staffId("007")
                .build();
        pushQualityOrderBORepository.add(pushQualityOrder);
    }*/
}
