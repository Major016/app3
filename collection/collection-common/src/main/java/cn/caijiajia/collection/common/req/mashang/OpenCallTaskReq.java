package cn.caijiajia.collection.common.req.mashang;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 马上AI创建任务请求体
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OpenCallTaskReq {
  private String taskName;              // 任务名称	Y
  private int taskType;	                // 任务启动方式，1手动 2定时。此次使用1手动	Y
  private String outboundDate;	        // 任务开始日期 格式：2019-07-23 09:00，注意：任务启动方式为2（定时），该字段必填；启动方式为1（手动），该字段会置为空	N / Y
  private String outboundExpireDate; 	// 任务外呼结束日期 格式：2019-07-24。外呼任务每天推送，每天过期，即推送当天日期	N
  private BigDecimal abandonRate;		// 放弃率 0~5，默认为3	N
  private int outboundStrategy;	        // 外呼方式（2-精准式、3-预测式），使用2-精准式	Y
  private int outboundLevel;		    // 优先级（最高、较高、中、较低、最低，5个等级，默认为中）使用最高优先级	Y
  private String unoutboundStartTime;	// 任务不外呼时间段-开始，格式：09:00 实际取值逻辑待定	N
  private String unoutboundEndTime;     // 任务不外呼时间段-结束，格式：18:00 实际取值逻辑待定	N
  private String robotId;	            // 机器人id，获取逻辑见 “3.4.1 机器人ID与机器人名称获取”	Y
  private String robotName;             // 机器人名称，机器人名称根据第1点中所配置队列对应的机器人名称	Y
  private String outboundNo;	        // 外呼号码，通过接口外呼号码组获取，外呼号码组的返回结果中，通过第1点中所配置队列对应的线路名称作为label来获取value作为该参数字段值	Y
  private int outboundCircleType;		// 外呼周期，默认1，weekday，目前只支持weekday=1	Y
  private String outboundCircleValue;   // 与outboundCircleType联动，值为：1,2,3,4,5,6,7 使用1,2,3,4,5,6,7	Y
  private String outboundTimeInterval;	// 外呼时段：[\"09:00-11:30\",\"13:30-14:00\",\"16:30-18:00\"] 或 "09:00-11:30,13:30-14:00,16:30-18:00" 实际取值逻辑待定	Y
  private int aiSeatsNum;               // ai座席数 测试阶段给5个坐席，建议通过配置文件配置	Y
  private int aiSeatsFlag;              // ai资源不够是否允许拨打，默认允许 1，0不允许	Y
  private String recallStatus;          // 允许重呼状态，多个用逗号分隔 15:关机 14:停机 9:占线 12:无法接通 5:未接 10:用户挂断 6:拨打失败 16:呼损 3:正在通话中	N
  private int maxRecallTimes;           // 重呼次数，默认0	N
  private int recallPeriodMin;       // 重呼间隔（分钟），最小5分钟    N

  /**
   * 黑名单参数组id,多个id逗号分开
   */
  private String blacklistGroupIds;
}
