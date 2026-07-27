import { requestType } from '~/config/enum.config';

const SERVICE = '';
const CONTROLLER = 'dayBatch';
const CONTROLLER1 = 'manualDayBatch';

export default {
  /**
   * 日批监控查询
   */
  monitoring: {
    service: SERVICE,
    controller: CONTROLLER,
    action: 'monitoring',
    type: requestType.Post,
  },
  /**
   * 日批手动处理
   */
  startManualJob: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'startManualJob',
    type: requestType.Post,
  },
  /**
   * 查询日批监控记录
   */
  findManualLog: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'findManualLog',
    type: requestType.Post,
  },
  /**
   * 检查跑批状态
   */
  checkjobStatus: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'checkjobStatus',
    type: requestType.Post,
  },
  /**
   * 数据恢复
   */
  recoveryData: {
    service: SERVICE,
    controller: 'dataRecovery',
    action: 'recoveryData',
    type: requestType.Get,
  },
  /**
   * 短信文件生成  - 执行Job
   */
   manualDayBatchJob: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'job/exec',
    type: requestType.Post,
  },
  /**
   * 短信文件生成  - 结果查询
   */
  manualDayBatchJobResult: {
    service: SERVICE,
    controller: CONTROLLER1,
    action: 'job/status',
    type: requestType.Get,
  },

}
