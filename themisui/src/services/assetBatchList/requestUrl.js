const proxy = CONTEXT_PATH;
/**
 * 获取资产包列表
 */
export const getBatchListUrl = `${proxy}asset/batch/list`;
/**
 * 获取公司列表
 */
export const getCompanyListUrl = `${proxy}company/name/list`;
/**
 * 出让
 */
export const soldUrl = `${proxy}asset/batch/sold`;
/**
 * 获取受让主体
 */
export const getAssignSubjectUrl = `${proxy}company/assignedSubject`;
/**
 * 获取债权主体
 */
export const getSubjectUrl = `${proxy}asset/transfer/subject/list`;
/**
 * 获取短信模板
 */
export const getSmsTemplateUrl = `${proxy}asset/sms/batch/template`;
/**
 * 发送短信
 */
export const sendSmsUrl = `${proxy}asset/sms/send/batch`;
/**
 * 材料推送
 */
export const pushUrl = `${proxy}asset/batch/sftp/push`;
/**
 * 生成短信回执
 */
export const generateSmsUrl = `${proxy}asset/batch/sms/contract/generate`;
/**
 * 获取短信回执结果
 */
export const getSmsSendResultUrl = `${proxy}asset/batch/sms/contract/count`;
/**
 * 生成协议
 */
export const generateAgreementUrl = `${proxy}asset/batch/debt/contract/generate`;

/**
 * 开启/关闭APP还款开关
 */
export const updateAppRepayUrl = `${proxy}asset/batch/support-app-repay/update`;
