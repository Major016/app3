package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 封卡测试发起
 */
@Data
public class SimSendMsgReq {

   /**
    * 操作类型
    */
   private String optType;
   /**
    * 手机号
    */
   private String phone;

   /**
    * 卡槽(1/2)，可选
    */
   private Integer simSlot;
}
