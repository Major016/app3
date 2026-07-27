package cn.fintecher.fplms.service.model.request;


import lombok.Data;

/**
 * 模版测试发起
 */
@Data
public class TmpltSendMsgReq {

   /**
    * 操作类型
    */
   private String tspType;
   /**
    * 内容
    */
   private String content;

   /**
    * 场景
    */
   private String scene;

   /**
    * 卡槽(1/2)，可选
    */
   private Integer simSlot;

}
