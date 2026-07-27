import loginController from './login.controller'
import companyController from "./company.controller"
import roleController from "./role.controller"
import systemLogController from "./system-log.controller"
import systemParamController from "./system-param.controller"
import departmentController from "./department.controller"
import userController from "./user.controller"
import userDeviceController from "./user-device.controller"
import outsourceSettleController from "./outsource-settle.controller"
import resourceController from "./resource.controller"
import codeRarameterController from "./code-parameter.controller"
import agentNumberController from './agent-number.controller'
import constantconfigController from './constantconfig.controller'
import blacklistManageController from './blacklist-manage.controller'
import telCodeManageController from './tel-code-manage.controller'
import workforceManageController from './workforce-manage.controller'
import userMigrationManageController from './user-migration-manage.controller'
import portraitFeatureConfController from '../common-service/customer-portrait'
import derateRuleConfigController from './derate-rule-config.controller'
import deductMoneyInquireController from './deduct-money-inquire.controller'
import faceController from './face.controller'
import selfNumberController from './self-number.controller'
import tenantConfigController from './tenant-config.controller'



export const managementService = {
  deductMoneyInquireController,
  derateRuleConfigController,
  loginController,
  companyController,
  roleController,
  systemLogController,
  systemParamController,
  departmentController,
  userController,
  userDeviceController,
  outsourceSettleController,
  resourceController,
  codeRarameterController,
  agentNumberController,
  constantconfigController,
  blacklistManageController,
  telCodeManageController,
  workforceManageController,
  userMigrationManageController,
  portraitFeatureConfController,
  faceController,
  selfNumberController,
  tenantConfigController
}
