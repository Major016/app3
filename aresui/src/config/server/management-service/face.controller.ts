import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "face";

export default {
  /**
   * 人脸认证记录
   */
  getFaceRecordList: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "recognize",
    type: requestType.Post
  },
  /**
   * 人脸认证照片查看
   */
  getRecordPhoto: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "recognize/record/photo",
    type: requestType.Get
  },

};
