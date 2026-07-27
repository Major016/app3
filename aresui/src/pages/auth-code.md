# 催收系统中权限配置文档说明

## 页面中权限码配置

催收系统中可以明确的设置某个页面在没有权限的时候不可以访问，使用的方案是在 vue-router 的 beforeResolve 钩子函数实现，在渲染页面之前获取该页面的配置，查看是否真实的具有操作权限，以告诉路由如何处理(进入还是跳转到指定的页面)，配置的方法是通过给页面组件装饰一个 <kbd>Auth</kbd> 的注解

```javascript
@Auth(391)
@Layout('workspace')
@Component({
  components: {  },
})
export default class ClientManage extends Vue{
    ...
}
```

| 一级菜单     | 二级菜单           | 权限码 | 备注                                     |
| :----------- | :----------------- | :----: | ---------------------------------------- |
| 案件管理     |                    |        | /case-import                             |
|              | 委托方管理         |  104   | -/client-manage                          |
|              | 案件导入           |  103   | -/introduction-case                      |
|              | 待分配案件         |  101   | -/undistributed-case                     |
| 电催管理     |                    |        | /telephone-collection-manage             |
|              | 待分配案件池       |  201   | -/tel-waiting-collect-case-manage        |
|              | 个人案件池         |  202   | -/tel-person-case-manage                 |
|              | 团队案件池         |  203   | -/tel-team-case-manage                   |
|              | 归 C 案件池        |  204   | -/tel-returnC-case-manage                |
|              | 结清案件池         |  205   | -/tel-settle-case-manage                 |
|              | 回收案件池         |  206   | -/tel-recover-case-manage                |
|              | 停催案件池         |  207   | -/tel-stop-case-manage                   |
| 外访管理     |                    |        | /visit-collection-manage                 |
|              | 待分配案件池       |  601   | -/visit-waiting-collect-case-manage      |
|              | 个人案件池         |  602   | -/visit-person-case-manage               |
|              | 团队案件池         |  603   | -/visit-team-case-manage                 |
|              | 归 C 案件池        |  604   | -/visit-returnC-case-manage              |
|              | 结清案件池         |  605   | -/visit-settle-case-manage               |
|              | 停催案件池         |  606   | -/visit-stop-case-manage                 |
|              | 外访监控           |  607   | -/visit-monitor                          |
|              | 回收案件池         |  608   | -/visit-recover-case-manage              |
| 智能催收     |                    |        | /smart-collection                        |
|              | 短信催收           |  2201  | -/message-collection                     |
|              | 邮件催收           |  2202  | -/mail-collection                        |
|              | 信函催收           |  2203  | -/letter-collection                      |
| 外访协催     |                    |        | /assist-manage                           |
|              | 待分配案件池       |  1501  | -/assist-visit-wait-distribution         |
|              | 协催案件           |  1502  | -/assist-visit-collection                |
| 诉讼管理     |                    |        | /assist-stay                             |
|              | 待分配案件池       |  1503  | -/assist-visit-stay                      |
|              | 诉讼案件           |  1504  | -/assist-case                            |
| 欺诈调查     |                    |        | /assist-fraud                            |
|              | 待分配案件         |  1505  | -/assist-anti-fraud-case-stay            |
|              | 欺诈调查           |  1506  | -/assist-anti-fraud-survey-case          |
| 核销管理     |                    |        | /case-verify-manage                      |
|              | 核销案件           |  1901  | -/case-verify                            |
| 委外催收管理 |                    |        | /outsource-manage                        |
|              | 受托方管理         |  1001  | -/commissioned-manage                    |
|              | 待分配案件池       |  1002  | -/stay-manage                            |
|              | 催收中案件池       |  1003  | -/collection-manage                      |
|              | 归 C 案件池        |  1004  | -/backC-manage                           |
|              | 结清案件池         |  1005  | -/settle-manage                          |
|              | 回收案件池         |  1006  | -/recycle-manage                         |
| 委外诉讼管理 |                    |        | /outer-stay                              |
|              | 诉讼待分配         |  1010  | -/lawsuit-manage                         |
|              | 诉讼案件           |  1011  | -/outsource-lawsuit-manage               |
| 委外结算管理 |                    |        | /outer-settle                            |
|              | 委外对账           |  1007  | -/outsource-reconciliation-manage        |
|              | 委外结算单         |  1008  | -/outsource-settle-manage                |
| 业务查询     |                    |        | /synthesize-query-manage                 |
|              | 还款查询           |  2307  | -/record-query                           |
|              | 呼入案件查询       |  2001  | -/inbound-query                          |
|              | 案件查询           |  2008  | -/case-info-query                        |
|              | 委外记录查询       |  2003  | -/query-case-out-record                  |
|              | 实时还款查询       |  2004  | -/repayment-record-query                 |
|              | 短信发送查询       |  2005  | -/message-send-record-query              |
|              | 策略分案查询       |  2007  | -/strategy-allot-record-query            |
| 报表管理     |                    |        | /report-manage                           |
|              | 催收员回款明细报表 |  2101  | -/repayment-report                       |
|              | 每日催收统计       |  2102  | -/collect-days-report                    |
|              | 委外催收明细报表   |  2303  | -/outsouce-collection-detail-report（X） |
|              | 回款统计表         |  2304  | -/payment-return-rate-report （X）       |
| 公共案件     |                    |        | /common-casespool-manage                 |
|              | 抢案案件           |  1801  | -/robbery-case                           |
|              | 信修案件           |  1802  | -/credit-repair-case                     |
| 审批管理     |                    |        | /approval-manage                         |
|              | 我的审核           |  1701  | -/own-approval                           |
|              | 审批类型设置       |  1702  | -/approval-category                      |
|              | 审批流程设置       |  1703  | -/approval-task                          |
| 模板管理     |                    |        | /template-manage                         |
|              | 导入模板           |  1603  | -/excel-template                         |
|              | 短信模板           |  1604  | -/message-template                       |
|              | 信函模板           |  1605  | -/letter-template                        |
|              | 邮件模板           |  1606  | -/mail-template                          |
|              | 话术模板           |  1607  | -/speech-template                        |
| 策略设置     |                    |        | /labeling-strategy                       |
|              | 委外结算策略       |   16   | -/outsource-settle                       |
|              | 委外佣金策略       |   17   | -/outsource-commission                   |
|              | 催收队列           |  2306  | -/labeling-strategy-config               |
|              | 分案策略           |   18   | -/strategy-config                        |
| 系统管理     |                    |        | /system-manage                           |
|              | 公司管理           |   11   | -/company-manage                         |
|              | 机构与用户管理     |   13   | -/user-manage                            |
|              | 角色管理           |   12   | -/role-manage                            |
|              | 系统参数管理       |   14   | -/system-parameter-manage                |
|              | 系统日志           |   15   | -/system-log                             |

## 按钮权限配置

还可以指定某个数据操作的按钮对其进行权限管理，这依托于 Vue 的指令系统实现了催收系统独有的 <b><kbd>v-auth</kbd></b>。

```html
<el-button v-auth="3091" @click="cdialog.modify = true;">新增委托方</el-button>
```

| 菜单名称       | 按钮名称       | 权限码 | 说明                              |
| :------------- | :------------- | :----: | --------------------------------- |
| 委托方管理     |                |        | client-manage                     |
|                | 新增委托方     |  105   |                                   |
|                | 修改           |  263   |                                   |
| 案件导入       |                |        | introduction-case                 |
|                | 案件导入       |  106   |                                   |
|                | 案件确认       |  107   |                                   |
|                | 案件删除       |  108   |                                   |
| 待分配案件     |                |        | undistributed-case                |
|                | 分案           |  109   |                                   |
| 待分配案件池   |                |        | tel-waiting-collect-case-manage   |
|                | 分案           |  208   |                                   |
| 个人案件池     |                |        | tel-person-case-manage            |
|                | 申请流转       |  209   |                                   |
| 团队案件池     |                |        | tel-team-case-manage              |
|                | 重新分案       |  210   |                                   |
|                | 申请流转       |  211   |                                   |
|                | 申请停催       |  212   |                                   |
|                | 回收案件       |  213   |                                   |
|                | 批量还款       |  218   |                                   |
|                | 还款           |  219   | 列表                              |
| 回收案件池     |                |        | tel-recover-case-manage           |
|                | 移入电催待分配 |  214   |                                   |
|                | 申请流转       |  215   |                                   |
| 停催案件池     |                |        | tel-stop-case-manage              |
|                | 分案           |  221   |                                   |
|                | 停催激活       |  217   |                                   |
| 待分配案件池   |                |        | visit-waiting-collect-case-manage |
|                | 分案           |  609   |                                   |
| 个人案件池     |                |        | visit-person-case-manage          |
|                | 申请流转       |  610   |                                   |
| 团队案件池     |                |        | visit-team-case-manage            |
|                | 重新分案       |  611   |                                   |
|                | 申请流转       |  612   |                                   |
|                | 申请停催       |  613   |                                   |
|                | 申请留案       |  614   |                                   |
|                | 回收案件       |  615   |                                   |
|                | 批量还款       |  222   |                                   |
|                | 还款           |  223   | 列表                              |
| 停催案件池     |                |        | visit-stop-case-manage            |
|                | 重新分案       |  616   |                                   |
|                | 停催激活       |  617   |                                   |
| 回收案件池     |                |        | visit-recover-case-manage         |
|                | 移入外访待分配 |  618   |                                   |
|                | 申请流转       |  619   |                                   |
| 短信催收       |                |        | message-collection                |
|                | 短信群发       |  2210  |                                   |
| 邮件催收       |                |        | mail-collection                   |
|                | 电子邮件群发   |  2211  |                                   |
| 信函催收       |                |        | letter-collection                 |
|                | 批量打印       |  2212  |                                   |
| 待分配案件池   |                |        | assist-visit-wait-distribution    |
|                | 分案           |  224   |                                   |
| 协催案件       |                |        | assist-visit-collection           |
|                | 留案           |  1509  |                                   |
|                | 重新分案       |  1510  |                                   |
| 待分配案件池   |                |        | assist-visit-stay                 |
|                | 诉讼分案       |  1511  |                                   |
|                | 委外诉讼分案   |  1512  |                                   |
| 诉讼案件       |                |        | assist-case                       |
|                | 重新分案       |  1513  |                                   |
|                | 诉讼跟进       |  1516  |                                   |
|                | 跟进查看       |  1517  |                                   |
|                | 费用维护       |  1518  |                                   |
| 待分配案件     |                |        | assist-anti-fraud-case-stay       |
|                | 分案           |  1514  |                                   |
| 欺诈调查       |                |        | assist-anti-fraud-survey-case     |
|                | 重新分案       |  1515  |                                   |
| 核销案件       |                |        | case-verify                       |
|                | 申请流转       |  1902  |                                   |
|                | 核销           |  1903  |                                   |
|                | 案件下载       |  1904  |                                   |
| 受托方管理     |                |        | commissioned-manage               |
|                | 查看           |  226   | 列表                              |
|                | 编辑           |  227   | 列表                              |
| 待分配案件池   |                |        | stay-manage                       |
|                | 分案           |  1012  |                                   |
| 催收中案件池   |                |        | collection-manage                 |
|                | 回收案件       |  1013  |                                   |
|                | 留案           |  1014  |                                   |
|                | 取消留案       |  1015  |                                   |
|                | 导入电催跟进   |  1016  |                                   |
|                | 导入外访跟进   |  1017  |                                   |
|                | 批量还款       |  228   |                                   |
|                | 还款           |  229   | 列表                              |
| 回收案件池     |                |        | recycle-manage                    |
|                | 移入委外待分配 |  1018  |                                   |
|                | 申请流转       |  1019  |                                   |
| 诉讼待分配     |                |        | lawsuit-manage                    |
|                | 分案           |  1025  |                                   |
| 诉讼案件       |                |        | outsource-lawsuit-manage          |
|                | 诉讼跟进       |  230   | 列表                              |
|                | 跟进查看       |  231   | 列表                              |
|                | 费用维护       |  232   | 列表                              |
| 委外对账       |                |        | outsource-reconciliation-manage   |
|                | 对账单导出     |  1020  |                                   |
|                | 对账单核对     |  1021  |                                   |
|                | 生成账单       |  1022  |                                   |
|                | 导入还款记录   |  1023  |                                   |
|                | 调账           |  233   | 列表                              |
| 委外结算单     |                |        | outsource-settle-manage           |
|                | 导出对账单     |  1024  |                                   |
|                | 查看明细       |  234   | 列表                              |
| 还款查询       |                |        | record-query                      |
|                | 导出           |  235   |                                   |
| 案件查询       |                |        | case-info-query                   |
|                | 案件导出       |  2009  |                                   |
|                | 催记导出       |  2010  |                                   |
|                | 导出录音       |  236   |                                   |
|                | 批注           |  237   | 列表                              |
| 抢案案件       |                |        | robbery-case                      |
|                | 分案           |  1803  |                                   |
|                | 抢案           |  1804  |                                   |
| 信修案件       |                |        | credit-repair-case                |
|                | 分案           |  1805  |                                   |
|                | 批量下载案件   |  1806  |                                   |
|                | 修复           |  238   | 列表                              |
|                | 查看           |  239   | 列表                              |
| 审批类型设置   |                |        | approval-category                 |
|                | 使能           |  240   |                                   |
| 审批流程设置   |                |        | approval-task                     |
|                | 新增流程       |  1704  |                                   |
|                | 修改           |  241   | 列表                              |
| 导入模板       |                |        | excel-template                    |
|                | 新增模板       |  1608  |                                   |
|                | 修改           |  242   | 列表                              |
|                | 删除           |  243   | 列表                              |
| 短信模板       |                |        | message-template                  |
|                | 新增模板       |  1609  |                                   |
|                | 修改           |  244   | 列表                              |
|                | 删除           |  245   | 列表                              |
| 信函模板       |                |        | letter-template                   |
|                | 新增模板       |  1610  |                                   |
|                | 修改           |  246   | 列表                              |
|                | 删除           |  247   | 列表                              |
| 邮件模板       |                |        | mail-template                     |
|                | 新增模板       |  1611  |                                   |
|                | 修改           |  248   | 列表                              |
|                | 删除           |  249   | 列表                              |
| 话术模板       |                |        | speech-template                   |
|                | 新增话术模板   |  1612  |                                   |
|                | 修改           |  250   | 列表                              |
|                | 删除           |  251   | 列表                              |
| 委外结算策略   |                |        | outsource-settle                  |
|                | 新增           |   26   |                                   |
|                | 编辑           |  252   | 列表                              |
|                | 查看           |  253   | 列表                              |
| 委外佣金策略   |                |        | outsource-commission              |
|                | 新增           |   27   |                                   |
|                | 编辑           |  254   | 列表                              |
|                | 查看           |  255   | 列表                              |
| 催收队列       |                |        | labeling-strategy-config          |
|                | 新建队列       |  256   |                                   |
|                | 手动执行       |  257   |                                   |
|                | 编辑           |  258   | 列表                              |
|                | 执行记录       |  259   | 列表                              |
| 分案策略       |                |        | strategy-config                   |
|                | 新增策略       |   28   |                                   |
|                | 编辑           |  260   | 列表                              |
|                | 执行记录       |  261   | 列表                              |
|                | 删除           |  262   | 列表                              |
| 机构与用户管理 |                |        | user-manage                       |
|                | 添加机构       |   20   |                                   |
|                | 新增用户       |   21   |                                   |
|                | 批量分配角色   |   22   |                                   |
|                | 开启分案       |   23   |                                   |
|                | 关闭分案       |   24   |                                   |
|                | 催收员等级     |   25   |                                   |
| 角色管理       |                |        | role-manage                       |
|                | 新增角色       |   19   |                                   |

---

> 其他还有系统管理，正常逻辑不给非系统管理员分配此菜单下二级菜单，因此无效配置此部分权限。
