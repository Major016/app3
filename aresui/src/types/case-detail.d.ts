import { MENU_CHANNEL } from "~/config/enum.config";

/**
 * 案件详情配置
 */
type DetailOptions = {
  /**
   * 案件从哪个页面打开，案件性质
   */
  menuChannel: MENU_CHANNEL;
  /**
   * 隐藏案件列表
   */
  hiddenCaseList?: boolean;
  /**
   * 隐藏行动面板，热键
   */
  hiddenAction?: boolean;
  /**
   * 隐藏催收状态
   */
  hiddenCollectionStatus?: boolean;
  /**
   * 隐藏批注按钮
   */
  hiddenRemark?: boolean;
  /**
   * 打开催收执行页的附件数据
   */
  otherData?: any;
};
