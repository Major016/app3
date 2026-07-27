// package cn.caijiajia.collection.service;
//
//
// import cn.caijiajia.collection.common.req.daihoubang.ImportCaseReq;
// import cn.caijiajia.collection.common.resp.daihoubang.CreateTaskResp;
// import cn.caijiajia.collection.common.resp.daihoubang.DhbBaseResp;
// import cn.caijiajia.collection.delegator.DhbDelegator;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
// @Component
// public class DhbService {
//
//     @Autowired
//     private DhbDelegator dhbDelegator;
//
//     /**
//      * 创建Task
//      * @return
//      */
//     public CreateTaskResp createTask(){
//         return dhbDelegator.createTask();
//     }
//
//     /**
//      * 导入委托案件
//      * @param importCaseReq
//      * @return
//      */
//     public DhbBaseResp importCase(ImportCaseReq importCaseReq){
//         return dhbDelegator.importCase(importCaseReq);
//     }
//
//     /**
//      * 查询Task结果
//      * @param taskId
//      * @return
//      */
//     public DhbBaseResp queryTaskResult(String taskId){
//         return dhbDelegator.queryTaskResult(taskId);
//     }
//
// }
