const baseUrl = window.CONTEXT_PATH;

/** 获取查询条件下获取统计信息-结案 */
export const apiCaseCheckCaseAndGetSumA = `${baseUrl}med/case/checkCaseAndGetSum?type=0`;

/** 获取查询条件下获取统计信息-分案 */
export const apiCaseCheckCaseAndGetSumB = `${baseUrl}med/case/checkCaseAndGetSum?type=1`;

/** 调解管理全部案件池分页查询 */
export const apiCaseList = `${baseUrl}med/case/list`;

/** 获取调解员列表 */
export const apiGetMedUserList = `${baseUrl}user/getMedUserList`;

/** 调解案件手工分案 */
export const apiCaseDistribute = `${baseUrl}med/case/manualDistribute`;

/** 调解案件结案 */
export const apiCaseClose = `${baseUrl}med/case/close`;

/** 获取立案通知书 */
export const apiCaseFileGet = `${baseUrl}med/case/file/get`;

/** 调解案件导出 */
export const apiCaseExport = `${baseUrl}med/case/export`;

/** 分片上传文件第1步：获取文件的唯一id */
export const apiFileStartChunk = `${baseUrl}file/part/startChunk`;

/** 分片上传文件第2步：分块上传 */
export const apiFileChunk = `${baseUrl}file/part/chunk`;

/** 分片上传文件第3步：合并分块数据 */
export const apiFileFinishChunk = `${baseUrl}file/part/finishChunk`;

/** 结案详情 */
export const apiCaseCloseDetail = `${baseUrl}med/case/close/detail`;

/** 结案详情附件下载 */
export const apiCaseCloseFileDownload = `${baseUrl}file/download`;

/** 获取调解中心列表 */
export const apiMedCenterList = `${baseUrl}med/center/auth/list`;

// 调解案件池-留案统计
export const queryLeaveCount = `${baseUrl}med/case/leave/count`;

// 留案
export const caseLeave = `${baseUrl}med/case/leave`;
