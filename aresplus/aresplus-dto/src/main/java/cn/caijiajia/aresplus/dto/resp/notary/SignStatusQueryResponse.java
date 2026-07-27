package cn.caijiajia.aresplus.dto.resp.notary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignStatusQueryResponse extends NotaryModel{

    private List<StatusInfo> statusInfoList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusInfo{
         /**
          * 事件的时间
          */
         private String time;

         /**
          * 事件名称，主要包含如下三种事件：
          * - 预览法律文书
          * - 点击“同意签署”按钮
          * - 意愿视频核验
          */
         private String event;

         /**
          * 事件描述，返回意愿视频核验的结果
          */
         private String description;
     }
}
