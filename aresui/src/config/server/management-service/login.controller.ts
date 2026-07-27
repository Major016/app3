import { requestType } from "~/config/enum.config";

// const SERVICE = ''
const SERVICE = "";
const CONTROLLER = "loginController";

export default {
  /**
   * 通过角色Id获取所有资源信息
   */
  getAllResourcesByRoleId: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getAllResourcesByRoleId",
    type: requestType.Post
  },
  /**
   * 通过userToken获取用户信息
   */
  getUserByToken: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "getUserByToken",
    type: requestType.Get
  },
  /**
   * 用户登录
   */
  login: {
    service: SERVICE,
    controller: CONTROLLER,
    // action: "login?p_u=cc13622167334e2da309fbaa4ee83f9a",
    action: "login",
    type: requestType.Post
  },
  /**
   * 退出登录
   */
  logout: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "logOut",
    type: requestType.Post
  },
  /**
   * 更新用户密码
   */
  updatePassword: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "updatePassword",
    type: requestType.Post
  },
  /**
   * 稽核查询
   */
  querylog: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "querylog",
    type: requestType.Post
  },

  /**
   * 稽核查询类型
   */
  queryRemarkType: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "queryRemarkType",
    type: requestType.Post
  },

  /**
   * 获取用户信息
   */
  getUserSimple: {
    service: SERVICE,
    controller: "user",
    action: "simple/get",
    type: requestType.Get
  },

  /**
   * 人脸识别预校验
   */
  faceRecognizeCheck: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "face/recognize/check",
    type: requestType.Post
  },

  /**
   * 查询人脸授权协议
   */
  faceAgreement: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "face/recognize/agreement",
    type: requestType.Get
  },
  /**
   * 获取人脸识别发起Url
   */
  faceRecognizeUrl: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "face/recognize/url",
    type: requestType.Post
  },
  /**
   * 开始考试
   */
  startExam: {
    service: SERVICE,
    controller: "exam",
    action: "start",
    type: requestType.Post
  },
  /**
   * 获取考试
   */
  getExam: {
    service: SERVICE,
    controller: "exam",
    action: "get",
    type: requestType.Post
  },
  /**
   * 提交考试
   */
  submitExam: {
    service: SERVICE,
    controller: "exam",
    action: "submit",
    type: requestType.Post
  }
};
