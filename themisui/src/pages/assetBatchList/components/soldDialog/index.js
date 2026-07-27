/*
 * @Author: lushuaibing
 * @Date: 2024-11-06 11:23:21
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-20 17:08:21
 * @Description: 出让弹窗
 */
import { setComponentData } from '@/utils';
import { getLargeSizeDialogSchema } from '@dataseed/amis-utils';
import {
  getAssignSubjectUrl,
  getCompanyListUrl,
  soldUrl,
} from '../../../../services/assetBatchList';
import {
  apiFileChunk,
  apiFileFinishChunk,
  apiFileStartChunk,
} from '../../../mediationCasePool/service';

const soldDialog = () => {
  return getLargeSizeDialogSchema({
    title: '出让',
    showCloseButton: false,
    showErrorMsg: false,
    closeOnEsc: true,
    data: {
      batchNo: '${batchNo}',
      transferSubjectDesc: '${transferSubjectDesc}',
      customerCount: '${customerCount}',
      caseCount: '${caseCount}',
      totalUnpaidAmt: '${totalUnpaidAmt}',
      totalUnpaidPrincipal: '${totalUnpaidPrincipal}',
    },
    body: [
      {
        type: 'alert',
        title: '确定出让？确定后将对资产包中所有案件打【已出让】标签！',
        level: 'info',
        showIcon: true,
      },
      {
        type: 'form',
        id: 'soldForm',
        api: {
          method: 'post',
          url: soldUrl,
          data: {
            companyCode: '${companyCode}',
            batchNo: '${batchNo}',
            fileIdEn: '${fileIdEn}',
            assignedSubjectId: '${assignedSubjectId}',
            remark: '${remark}',
            paymentAmount: '${paymentAmount}',
          },
          adaptor: () => ({ status: 0, msg: '操作成功' }),
        },
        body: [
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '资产包批次号',
                name: 'batchNo',
              },
              {
                type: 'static',
                label: '债权主体',
                name: 'transferSubjectDesc',
              },
              {
                type: 'static',
                label: '客户数',
                name: 'customerCount',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'static',
                label: '资产笔数',
                name: 'caseCount',
              },
              /** 资产总额 存在时展示 */
              {
                type: 'static-number',
                label: '资产总额',
                name: 'totalUnpaidAmt',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(totalUnpaidAmt, "number")}',
              },
              /** 资产总额 不存在时展示 */
              {
                type: 'static',
                label: '资产总额',
                name: 'totalUnpaidAmt',
                visibleOn: '${!ISTYPE(totalUnpaidAmt, "number")}',
              },
              /** 债转本金总额 存在时展示 */
              {
                type: 'static-number',
                label: '债转本金总额',
                name: 'totalUnpaidPrincipal',
                kilobitSeparator: true,
                affix: '（元）',
                precision: 2,
                visibleOn: '${ISTYPE(totalUnpaidPrincipal, "number")}',
              },
              /** 债转本金总额 不存在时展示 */
              {
                type: 'static',
                label: '债转本金总额',
                name: 'totalUnpaidPrincipal',
                visibleOn: '${!ISTYPE(totalUnpaidPrincipal, "number")}',
              },
            ],
          },
          {
            type: 'group',
            body: [
              {
                type: 'select',
                label: '公司简称',
                name: 'companyCode',
                labelField: 'shortName',
                valueField: 'companyCode',
                required: true,
                autoComplete: {
                  method: 'post',
                  url: getCompanyListUrl,
                  data: {
                    shortName: '${term|default:undefined}',
                    pageSize: 5,
                    pageNum: 1,
                    status: 'ENABLED',
                    type: 'ASSET',
                  },
                  adaptor: (resData) => {
                    return resData?.list || [];
                  },
                },
                placeholder: '选择公司简称',
              },
              {
                type: 'select',
                label: '受让主体',
                name: 'assignedSubjectId',
                labelField: 'fullName',
                valueField: 'id',
                required: true,
                placeholder: '选择受让主体',
                source: {
                  method: 'get',
                  url: getAssignSubjectUrl,
                  data: {
                    companyCode: '${companyCode}',
                  },
                  sendOn: '${companyCode}',
                  trackExpression: '${companyCode}',
                },
              },
              {
                type: 'input-number',
                label: '打款金额',
                name: 'paymentAmount',
                required: true,
                placeholder: '输入打款金额',
                precision: 2,
                validations: {
                  minimum: 0.01,
                  maximum: '${totalUnpaidAmt || 0}',
                },
                validationErrors: {
                  minimum: '输入的数字要大于0',
                  maximum: '输入的数字不能超过资产总金额',
                },
                validateOnChange: true,
              },
            ],
          },
          {
            type: 'input-file',
            name: 'fileIdEn',
            label: '上传附件',
            accept: '.jpg,.png,.jpeg,.pdf,.zip,.JPG,.PNG,.JPEG,.PDF,.ZIP',
            maxSize: 1024 * 1024 * 10,
            maxLength: 1,
            useChunk: true,
            required: true,
            downloadUrl: false,
            description: '支持jpg、png、jpeg、pdf或zip格式文件',
            onEvent: {
              /**
               * 监听上传状态
               * 当成功、失败、移除时会触发，设置isUploading为false
               * 当上传文件不符合要求时记录，并在点确认时拦截
               */
              change: {
                actions: [
                  {
                    componentId: 'soldForm',
                    actionType: 'setValue',
                    args: {
                      value: {
                        isInvalid: '${event.data.file.state === "invalid"}',
                      },
                    },
                  },
                  {
                    componentId: 'soldForm',
                    actionType: 'setValue',
                    args: {
                      value: {
                        isUploading: false,
                      },
                    },
                  },
                ],
              },
            },
            startChunkApi: {
              url: apiFileStartChunk,
              adaptor(payload = {}, res) {
                const isSuccess = res.code === 17000200;

                // 更新"是否正在上传"状态为true
                setComponentData('soldForm', {
                  isUploading: isSuccess,
                });

                return {
                  status: isSuccess ? 0 : 1,
                  data: { ...payload },
                };
              },
            },
            chunkApi: {
              url: apiFileChunk,
              adaptor(payload, res) {
                const isSuccess = res.code === 17000200;

                return {
                  status: isSuccess ? 0 : 1,
                  data: {
                    ...payload,
                  },
                };
              },
            },
            finishChunkApi: {
              url: apiFileFinishChunk,
              adaptor(payload, res) {
                const isSuccess = res.code === 17000200;

                return {
                  status: isSuccess ? 0 : 1,
                  data: {
                    ...payload,
                  },
                };
              },
            },
          },
          {
            name: 'remark',
            type: 'textarea',
            label: '备注',
            placeholder: '输入备注',
            maxLength: 100,
            required: true,
            showCounter: true,
          },
        ],
      },
    ],
  });
};

export default soldDialog;
