//package cn.caijiajia.aresplus;
//
//import cn.caijiajia.aresplus.application.service.personmgm.PersonManagementTaskService;
//import cn.caijiajia.aresplus.application.service.personmgm.PersonMgmBpmService;
//import cn.caijiajia.aresplus.infrastructure.mapper.*;
//import cn.caijiajia.aresplus.infrastructure.pojo.*;
//import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
//import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
//import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
//import com.alibaba.fastjson.JSON;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.web.client.RestTemplate;
//
//import javax.annotation.Resource;
//import java.util.List;
//import java.util.Map;
//
///**
// * @Author dengyuanshuai
// * @Description
// * @Date 2023/6/16
// */
//@SpringBootTest(classes = AresplusApplication.class)
//@RunWith(SpringJUnit4ClassRunner.class)
//public class BpmTest {
//    @Autowired
//    FlowplusFeignDelegator flowplusFeignDelegator;
//
//    @Autowired
//    PersonManagementTaskService personManagementTaskService;
//    @Resource
//    private PersonManagementTaskMapper personManagementTaskMapper;
//
//    @Resource
//    private PersonManagementTaskExecutionMapper personManagementTaskExecutionMapper;
//
//    @Resource
//    private PersonManagementTaskUserMapper personManagementTaskUserMapper;
//
//    @Autowired
//    RestTemplate restTemplate;
//    @Autowired
//    PersonMgmBpmService personMgmBpmService;
//
//    @Test
//    public void createPersoninfoBpmOrderTest(){
//        Map<String, Object> variables;
//        String processKey="collection_personinfo_adj";
//        String variablesStr = "{\n" +
//                "        \"dataMap\": {\n" +
//                "            \"bpmSecondCategory\": \"离职类\",\n" +
//                "            \"bpmThirdCategory\": \"主动离职率小于等于百8且案件组内协催消化\",\n" +
//                "            \"userCount\": 3,\n" +
//                "            \"userRealNames\": \"人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B,人员C,人员A,人员B\",\n" +
//                "            \"applyReason\": \"这是一段申请理由！\",\n" +
//                "            \"applyUserRealName\": \"马永志\",\n" +
//                "            \"applyUserOrg\": \"上海总部/技术中心/测试部/企业架构测试组\"\n" +
//                "        },\n" +
//                "        \"changeInfo\": {\n" +
//                "            \"tableColumns\": [\n" +
//                "                {\n" +
//                "                    \"title\": \"变更状态\",\n" +
//                "                    \"key\": \"changeType\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"人员\",\n" +
//                "                    \"key\": \"user\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"组织机构\",\n" +
//                "                    \"key\": \"PERSON_INFO_ORG\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"人员类型\",\n" +
//                "                    \"key\": \"PERSON_INFO_TYPE\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"是否管理员\",\n" +
//                "                    \"key\": \"PERSON_INFO_ADMIN\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"座席辅助类型\",\n" +
//                "                    \"key\": \"PERSON_INFO_ASSIST\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"模块\",\n" +
//                "                    \"key\": \"PERSON_INFO_MODEL\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"角色\",\n" +
//                "                    \"key\": \"PERSON_INFO_ROLE\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"分案开关\",\n" +
//                "                    \"key\": \"PERSON_INFO_CASE_SWITCH\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"分案系数\",\n" +
//                "                    \"key\": \"PERSON_INFO_CASE_COEFFICIENT\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"title\": \"规则码资源\",\n" +
//                "                    \"key\": \"PERSON_INFO_RULE_ADJUST\"\n" +
//                "                }\n" +
//                "            ],\n" +
//                "            \"tableDetails\": [\n" +
//                "                {\n" +
//                "                    \"changeType\": \"变更前\",\n" +
//                "                    \"user\": \"人员A\",\n" +
//                "                    \"PERSON_INFO_ORG\": \"贷后催收系统/上海运营中心/新人业务组/XX组\",\n" +
//                "                    \"PERSON_INFO_TYPE\": \"类型A\",\n" +
//                "                    \"PERSON_INFO_ADMIN\": \"是\",\n" +
//                "                    \"PERSON_INFO_ASSIST\": \"参与\",\n" +
//                "                    \"PERSON_INFO_MODEL\": \"模块A\",\n" +
//                "                    \"PERSON_INFO_ROLE\": \"角色A\",\n" +
//                "                    \"PERSON_INFO_CASE_SWITCH\": \"关闭\",\n" +
//                "                    \"PERSON_INFO_CASE_COEFFICIENT\": 1.1,\n" +
//                "                    \"PERSON_INFO_RULE_ADJUST\": \"S1202-手工\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"changeType\": \"变更前\",\n" +
//                "                    \"user\": \"人员B\",\n" +
//                "                    \"PERSON_INFO_ORG\": \"贷后催收系统/上海运营中心/新人业务组/XX组\",\n" +
//                "                    \"PERSON_INFO_TYPE\": \"类型b\",\n" +
//                "                    \"PERSON_INFO_ADMIN\": \"是\",\n" +
//                "                    \"PERSON_INFO_ASSIST\": \"参与\",\n" +
//                "                    \"PERSON_INFO_MODEL\": \"模块b\",\n" +
//                "                    \"PERSON_INFO_ROLE\": \"角色b\",\n" +
//                "                    \"PERSON_INFO_CASE_SWITCH\": \"关闭\",\n" +
//                "                    \"PERSON_INFO_CASE_COEFFICIENT\": 1.0,\n" +
//                "                    \"PERSON_INFO_RULE_ADJUST\": \"S1201-手工\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"changeType\": \"变更后\",\n" +
//                "                    \"user\": \"/\",\n" +
//                "                    \"PERSON_INFO_ORG\": \"贷后催收系统/上海运营中心/新人业务组/8888组\",\n" +
//                "                    \"PERSON_INFO_TYPE\": \"类型z\",\n" +
//                "                    \"PERSON_INFO_ADMIN\": \"否\",\n" +
//                "                    \"PERSON_INFO_ASSIST\": \"参与\",\n" +
//                "                    \"PERSON_INFO_MODEL\": \"模块z\",\n" +
//                "                    \"PERSON_INFO_ROLE\": \"角色z\",\n" +
//                "                    \"PERSON_INFO_CASE_SWITCH\": \"开启\",\n" +
//                "                    \"PERSON_INFO_CASE_COEFFICIENT\": 1.0,\n" +
//                "                    \"PERSON_INFO_RULE_ADJUST\": \"S1203-手工z\"\n" +
//                "                }\n" +
//                "            ],\n" +
//                "            \"otherInfo\": [\n" +
//                "                {\n" +
//                "                    \"key\": \"PERSON_INFO_CASE_ADJUST\",\n" +
//                "                    \"value\": \"案件次日均撒\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"key\": \"PERSON_INFO_AGENT_ADJUST\",\n" +
//                "                    \"value\": \"坐席号移除\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"key\": \"PERSON_INFO_MOBILE_ADJUST\",\n" +
//                "                    \"value\": \"手机账号移除\"\n" +
//                "                },\n" +
//                "                {\n" +
//                "                    \"key\": \"PERSON_INFO_SCHEDULE_ADJUST\",\n" +
//                "                    \"value\": \"http://lattebank-aresplus-sit.oss-cn-beijing.aliyuncs.com/excel/upload/20230614e571e35d-74a1-45b1-8c15-a2da354fe6b9.xlsx?Expires=1687227457&OSSAccessKeyId=STS.NTb5wxPCQaxbiRqgGciGPwWjF&Signature=t7NNwFxfd4%2BLDvwtd8cFcS6v8cQ%3D&security-token=CAIShwJ1q6Ft5B2yfSjIr5fXfs3MvZxw1rqJa3TAg0c2Zch8mJLBpDz2IH1NeXJqBO0Xsvo3mWxR7PYalol6U4dfQkjJKMJq449P9R66JtOf65Pvt%2BFb1c3gRDPJUUZyfnQPhryrIunGc9KBNnrm9EYqs5aYGBymW1u6S%2B7r7bdsctUQWCShcDNCH604DwB%2BqcgcRxCzXLTXRXyMuGfLC1dysQdRkH527b%2FFoveR8R3Dllb3uIR3zsbTWsH9MZkxYsYiDYzvhrMtK%2FH7vXQOu0QQxsBfl7dZ%2FDrLhNaZDmRK7g%2BOW%2BiuqYA2cVQjO%2FVrR%2FAc8aSlz60goIzajYns0xJQJvHk8pRawDFBqhqAAVuyu0H%2BSSWrdC6qrLIzBeHTOqjhmI1%2BOX0UqnnRu33YTFXJYCuMuQs5h3qYu7iw7IYHL085LQOLIEIud0a4YSKIcYh7EyhLJs%2F6JK7CkZIrIvLyvBaLJ2PYsWo68pMwoQ%2BqIWSqea2CHxJfjT49Je%2Fdamao2yk1Bh2mBSSavJ7j\"\n" +
//                "                }\n" +
//                "            ]\n" +
//                "        },\n" +
//                "        \"replaceInfo\": [\n" +
//                "            {\n" +
//                "                \"key\": \"userName\",\n" +
//                "                \"value\": \"人员XX\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_ORG_SWITCH\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_ADMIN_SWITCH\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_MODLE_SWITCH\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_PERSON_TYPE_SWITCH\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_CASE_SWITCH\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_CASE_PROPORTION\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_ROLE\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_RULE_CODE\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_CASE\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_MONTH_ALLOCATED_AMOUNT\",\n" +
//                "                \"value\": \"是\"\n" +
//                "            },\n" +
//                "            {\n" +
//                "                \"key\": \"REPLACE_SCHEDULE_ADJUST\",\n" +
//                "                \"value\": \"http://lattebank-aresplus-sit.oss-cn-beijing.aliyuncs.com/excel/upload/20230614e571e35d-74a1-45b1-8c15-a2da354fe6b9.xlsx?Expires=1687227457&OSSAccessKeyId=STS.NTb5wxPCQaxbiRqgGciGPwWjF&Signature=t7NNwFxfd4%2BLDvwtd8cFcS6v8cQ%3D&security-token=CAIShwJ1q6Ft5B2yfSjIr5fXfs3MvZxw1rqJa3TAg0c2Zch8mJLBpDz2IH1NeXJqBO0Xsvo3mWxR7PYalol6U4dfQkjJKMJq449P9R66JtOf65Pvt%2BFb1c3gRDPJUUZyfnQPhryrIunGc9KBNnrm9EYqs5aYGBymW1u6S%2B7r7bdsctUQWCShcDNCH604DwB%2BqcgcRxCzXLTXRXyMuGfLC1dysQdRkH527b%2FFoveR8R3Dllb3uIR3zsbTWsH9MZkxYsYiDYzvhrMtK%2FH7vXQOu0QQxsBfl7dZ%2FDrLhNaZDmRK7g%2BOW%2BiuqYA2cVQjO%2FVrR%2FAc8aSlz60goIzajYns0xJQJvHk8pRawDFBqhqAAVuyu0H%2BSSWrdC6qrLIzBeHTOqjhmI1%2BOX0UqnnRu33YTFXJYCuMuQs5h3qYu7iw7IYHL085LQOLIEIud0a4YSKIcYh7EyhLJs%2F6JK7CkZIrIvLyvBaLJ2PYsWo68pMwoQ%2BqIWSqea2CHxJfjT49Je%2Fdamao2yk1Bh2mBSSavJ7j\"\n" +
//                "            }\n" +
//                "        ]\n" +
//                "    }";
//        variables=JSON.parseObject(variablesStr);
//        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
//                // 流程唯一标识
//                .processKey(processKey)
//                .issue("dengyuanshuai2023-06-21发起的【贷后人员信息变更】流程")
//                // 任务描述
//                .description("贷后人员信息变更流程")
//                //任务简要说明（用于移动端显示）
//                .summary("贷后人员信息变更流程")
//                // 流程变量，这些数据会在回调的时候全部返回
//                .variables(variables)
//                .build();
//        ProcessInstanceResp processInstanceResp1 = restTemplate.postForObject("http://oa.dmz.sit.caijj.net/oaplus/process-instances?p_u=d0fee7ad-2375-4a30-acb7-cd58307671a2", processInstanceReq, ProcessInstanceResp.class);
//        System.out.println(JSON.toJSONString(processInstanceResp1));
//    }
//
//    @Test
//    public void deletetest(){
//        Long taskId = 177L;
//        personManagementTaskService.deleteTaskById(taskId);
//    }
//
//    @Test
//    public void testbpm2(){
//        Long taskId = 177L;
//        PersonManagementTask personManagementTask = personManagementTaskMapper.selectByPrimaryKey(taskId);
//        PersonManagementTaskUserExample personManagementTaskUserExample = new PersonManagementTaskUserExample();
//        personManagementTaskUserExample.createCriteria()
//                .andTaskIdEqualTo(taskId);
//        List<PersonManagementTaskUser> personManagementTaskUsers = personManagementTaskUserMapper.selectByExample(personManagementTaskUserExample);
//        PersonManagementTaskExecutionExample personManagementTaskExecutionExample = new PersonManagementTaskExecutionExample();
//        personManagementTaskExecutionExample.createCriteria()
//                .andTaskIdEqualTo(taskId);
//        List<PersonManagementTaskExecution> personManagementTaskExecutions = personManagementTaskExecutionMapper.selectByExampleWithBLOBs(personManagementTaskExecutionExample);
//
//        String bpmOrderNo = personMgmBpmService.createBpmOrder(personManagementTask,personManagementTaskUsers,personManagementTaskExecutions);
//        personManagementTask.setBpmOrderNo(bpmOrderNo);
//        personManagementTaskMapper.updateByPrimaryKeySelective(personManagementTask);
//    }
//
//}
