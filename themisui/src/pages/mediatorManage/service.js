const baseUrl = window.CONTEXT_PATH;

/** 获取调解用户管理列表 */
export const apiUserMangeMedList = `${baseUrl}user/manage/med/list`;

/** 调解员证件照保存【新增or更新】 */
export const apiUserMangePhotoSave = `${baseUrl}user/manage/med/id/photo/save`;

/** 获取调解员证件照 */
export const apiUserMangePhotoGet = `${baseUrl}user/manage/med/id/photo/get`;

/** 获取用户管理详情 */
export const apiUserMangeMedGet = `${baseUrl}user/manage/med/get`;
