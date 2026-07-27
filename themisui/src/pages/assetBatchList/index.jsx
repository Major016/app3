/* eslint-disable */
/*
 * @Author: lushuaibing
 * @Date: 2024-11-05 17:17:48
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 11:33:47
 * @Description: 资产包列表
 */
import { useAuth } from '@/hooks';
import { render as renderAmis } from '@dataseed/amis';
import { generateCommonPage, getBasicListSchemaV2 } from '@dataseed/amis-utils';
import { history, useOutletContext } from 'umi';
import {
  getBatchListUrl,
  getSmsTemplateUrl,
} from '../../services/assetBatchList';
import {
  generateAgreementDialog,
  generateSmsDialog,
  packetDialog,
  pushDialog,
  sendMsgDialog,
  soldDialog,
} from './components';
import { columns, search, searchParams } from './constant';

const AssetBatchList = () => {
  const checkAuth = useAuth();
  const { env } = useOutletContext();
  /** 查看 封包 出让 发送短信 推送材料 生成协议 查看协议 生成短信回执 APP还款 */
  const [
    LOOK,
    PACKET,
    SOLD,
    SEND,
    PUSH,
    GENERATE,
    LOOK_GENERATE,
    GENERATE_MSG,
    APP_REPAY,
  ] = checkAuth([1052, 1053, 1054, 1055, 1056, 1057, 1058, 1059, 1184]);
  return (
    <div className="asset-batch-list">
      {renderAmis(
        generateCommonPage({
          type: 'page',
          body: [
            getBasicListSchemaV2({
              id: 'asset-batch-list',
              filterFormAdvanceSearchAble: true,
              filter: {
                title: '',
                body: search,
                actions: [
                  {
                    type: 'button',
                    label: '重置',
                    actionType: 'reset',
                  },
                  {
                    type: 'button',
                    label: '查询',
                    level: 'primary',
                    actionType: 'submit',
                  },
                ],
              },
              api: {
                url: getBatchListUrl,
                method: 'post',
                data: searchParams,
                adaptor: (resData) => {
                  return {
                    items: resData?.list || [],
                    count: resData?.total || 0,
                  };
                },
              },
              columns: [
                ...columns,
                {
                  label: '操作',
                  type: 'operation',
                  fixed: 'right',
                  width: 150,
                  buttons: [
                    {
                      type: 'button',
                      label: '查看案件',
                      level: 'link',
                      onClick: (_, data) => {
                        history?.push(
                          `/asset-case-manage/all-case-pool?batchNo=${
                            data?.data?.batchNo || ''
                          }`,
                        );
                      },
                      visibleOn: '${LOOK}',
                    },
                    {
                      type: 'button',
                      label: '封包',
                      level: 'link',
                      actionType: 'dialog',
                      dialog: packetDialog(),
                      visibleOn: '${batchStatus === "WAIT_PACKET" && PACKET}', // 资产包状态为【待封包】时展示此按钮
                    },
                    {
                      type: 'button',
                      label: '出让',
                      level: 'link',
                      actionType: 'dialog',
                      dialog: soldDialog(),
                      visibleOn:
                        '${ARRAYSOME(["PACKET"], item => item === batchStatus) && SOLD}',
                    },
                    {
                      type: 'button',
                      label: '发送短信',
                      level: 'link',
                      actionType: 'ajax',
                      api: {
                        method: 'get',
                        url: getSmsTemplateUrl,
                        data: {
                          batchNo: '${batchNo}',
                        },
                        adaptor: (resData) => {
                          return {
                            smsTemplates: resData || [],
                          };
                        },
                      },
                      feedback: sendMsgDialog(),
                      visibleOn:
                        '${ARRAYSOME(["TO_SEND_TRANSFER_MSG"], item => item === batchStatus) && SEND}',
                    },
                    {
                      type: 'button',
                      label: '材料推送',
                      level: 'link',
                      actionType: 'dialog',
                      dialog: pushDialog(),
                      visibleOn:
                        '${ARRAYSOME(["SOLD"], item => item === batchStatus) && PUSH}',
                    },
                    {
                      /** 跳转页面 */
                      type: 'button',
                      label: '查看协议',
                      level: 'link',
                      onClick: (_, data) => {
                        history?.push(
                          `/synthesis-manage/protocol-manage?batchNo=${
                            data?.data?.batchNo || ''
                          }`,
                        );
                      },
                      visibleOn:
                        '${ARRAYSOME(["TO_SEND_TRANSFER_MSG", "PACKET", "SOLD"], item => item === batchStatus) && debtContractStatus === "1" && LOOK_GENERATE}',
                    },
                    {
                      type: 'button',
                      label: '生成协议',
                      level: 'link',
                      actionType: 'dialog',
                      dialog: generateAgreementDialog(),
                      visibleOn:
                        '${ARRAYSOME(["TO_SEND_TRANSFER_MSG", "PACKET", "SOLD"], item => item === batchStatus) && debtContractStatus === "0" && GENERATE}',
                    },
                    {
                      type: 'button',
                      label: '生成短信回执',
                      level: 'link',
                      actionType: 'dialog',
                      dialog: generateSmsDialog(),
                      visibleOn:
                        '${ARRAYSOME(["SOLD"], item => item === batchStatus) && !sendSmsReceipt && GENERATE_MSG}',
                    },
                  ],
                },
              ],
            }),
          ],
        }),
        {
          data: {
            LOOK,
            PACKET,
            SOLD,
            SEND,
            PUSH,
            GENERATE,
            LOOK_GENERATE,
            GENERATE_MSG,
            APP_REPAY,
          },
        },
        env,
      )}
    </div>
  );
};

export default AssetBatchList;
