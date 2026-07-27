import smaController from "./sma-controller";
import appVersionController from "./app-version.controller";
import badgeController from "./badge.controller";
import dataPoolController from "./data-pool.controller";
import dataDictController from "./data-dict.controller";
import uploadFileController from "./upload-file.controller";
import reminderMessageController from "./reminder-message.controller";
import softphoneController from "./softphone.controller";
import heccSoftphoneController from "./hecc-softphone.controller";
import messageController from "./message.controller";
import portraitFeatureConfController from "./customer-portrait";
import cloudWechatController from "./cloud-wechat-controller";

export const commonService = {
  appVersionController,
  badgeController,
  dataDictController,
  smaController,
  uploadFileController,
  dataPoolController,
  reminderMessageController,
  softphoneController,
  messageController,
  portraitFeatureConfController,
  cloudWechatController,
  heccSoftphoneController
};
