import { requestType } from "~/config/enum.config";

const SERVICE = "";
const CONTROLLER = "aresplus/department";
const PERSONCONTROLLER = 'aresplus/peopleManage/ruleConfig';

export default {
  /**
   * 组织机构查询接口
   */
  queryAllDepartments: {
    service: SERVICE,
    controller: CONTROLLER,
    action: "queryAllDepartments",
    type: requestType.Get,
  },

  /**
   * 获取常量接口
   */
   constantQuery: {
    service: SERVICE,
    controller: 'aresplus/constantconfig',
    action: "query",
    type: requestType.Get,
  },

  /**
   * 获取角色接口
   */
     getAllDataRoles: {
      service: SERVICE,
      controller: 'aresplus/role',
      action: "getAllRoles",
      type: requestType.Get,
    },

  /**
   * 获取角色接口
   */
   getAllRoles: {
    service: SERVICE,
    controller: 'roleController',
    action: "",
    type: requestType.Post,
  },

  /**
   * 获取规则码接口
   */
     getEnableRule: {
      service: SERVICE,
      controller: 'caseQueueController',
      action: "",
      type: requestType.Post,
    },

  /**
   * 人员管理列表接口
   */
   query: {
      service: SERVICE,
      controller: PERSONCONTROLLER,
      action: "query",
      type: requestType.Get,
    },

  /**
   * 新增
   */
   save: {
    service: SERVICE,
    controller: PERSONCONTROLLER,
    action: "save",
    type: requestType.Post,
  },

  /**
   * 编辑
   */
   update: {
    service: SERVICE,
    controller: PERSONCONTROLLER,
    action: "update",
    type: requestType.Post,
  },

  /**
   * 复制
   */
   copy: {
    service: SERVICE,
    controller: PERSONCONTROLLER,
    action: "copy",
    type: requestType.Post,
  },

  /**
   * 批量停用
   */
   batchStop: {
    service: SERVICE,
    controller: PERSONCONTROLLER,
    action: "batchStop",
    type: requestType.Post,
  },

  /**
   * 替补人
   */
   getUserController: {
    service: SERVICE,
    controller: "userController",
    action: "getAllUsers",
    type: requestType.Post
  },

  /**
   * 全部用户
   */
   getAllUserBaseInfo: {
    service: SERVICE,
    controller: "user",
    action: "getAllUsers",
    type: requestType.Post
  },

  /**
   * 上传文件
   */
   getImportSchedulingTemplate: {
    service: SERVICE,
    controller: PERSONCONTROLLER,
    action: "importSchedulingTemplate",
    type: requestType.Post
  },

  /**
   * 在职管理
   */
   create: {
      service: SERVICE,
      controller: 'peopleManage/taskInfo',
      action: "create",
      type: requestType.Post
    },


  /**
   * 任务执行
   */
   getTaskQuery: {
    service: SERVICE,
    controller: 'aresplus/peopleManage/ruleTask',
    action: "query",
    type: requestType.Get
  },

  /**
   * 任务停止运行
   */
    suspend: {
      service: SERVICE,
      controller: 'aresplus/peopleManage/ruleTask',
      action: "suspend",
      type: requestType.Post
    },

  /**
   * 任务明细查看
   */
     detail: {
      service: SERVICE,
      controller: 'aresplus/peopleManage/taskInfo',
      action: "detail",
      type: requestType.Get
    },

  /**
   *  人员明细下载接口
   */
    getImportFile: {
      service: SERVICE,
      controller: 'aresplus/peopleManage/taskInfo',
      action: "file",
      type: requestType.Get
    }
}