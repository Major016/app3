/* eslint-disable no-template-curly-in-string */
import { getMiddleSizeDialogSchema } from '@dataseed/amis-utils';

import { fileDownload } from '@/utils/fileDownload';

import { apiCaseCloseDetail, apiCaseCloseFileDownload } from '../service';

export default getMiddleSizeDialogSchema({
  title: '结案详情',
  showErrorMsg: false,
  showLoading: false,
  // 详情接口某个字段没有返回，会去取外层列表行的数据，这里配置data解决该问题
  data: { medSerial: '${medSerial}' },
  body: {
    type: 'form',
    id: 'closeCaseDetailForm',
    // 属性配置无效
    canAccessSuperData: false,
    labelWidth: 120,
    static: true,
    /** 结案详情接口 */
    initApi: {
      method: 'get',
      url: apiCaseCloseDetail,
      data: {
        medSerial: '${medSerial}', // 调解流水号
      },
    },
    body: [
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'medNo',
            label: '调解案号',
          },
          {
            type: 'input-text',
            name: 'applyName',
            label: '申请人名称',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'respondentName',
            label: '被申请人姓名',
          },
          {
            type: 'input-text',
            name: 'channelCustNo',
            label: '客户唯一标识',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-number',
            name: 'medMoney',
            label: '申请调解总金额',
            suffix: '（元）',
            precision: 2,
          },
          {
            type: 'ds-date-picker',
            name: 'medFilingDate',
            label: '调解立案日期',
            format: 'YYYY-MM-DD',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'medOperatorName',
            label: '调解员',
          },
          {
            type: 'input-text',
            name: 'caseStatusDesc',
            label: '案件状态',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'static-tag',
            label: '调解结果',
            name: 'medStatusDesc',
            displayMode: 'bordered',
            color: "${medStatusDesc === '调解成功' ? 'success' : 'error'}",
            visibleOn: '${medStatusDesc}',
          },
          {
            type: 'static',
            label: '调解结果',
            name: 'medStatusDesc',
            visibleOn: '${!medStatusDesc}',
          },
          {
            type: 'input-text',
            name: 'resolvedWayDesc',
            label: '结案方式',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'input-text',
            name: 'resolvedOperatorName',
            label: '结案申请人',
          },
          {
            type: 'ds-date-picker',
            name: 'resolvedDate',
            label: '结案时间',
            format: 'YYYY-MM-DD HH:mm:ss',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'textarea',
            name: 'resolvedMsg',
            label: '结案说明',
          },
        ],
      },
      {
        type: 'group',
        body: [
          {
            type: 'static',
            label: '附件',
            name: 'file',
            visibleOn: '${!file}',
          },
          {
            type: 'combo',
            name: 'file',
            label: '附件',
            visibleOn: '${file}',
            items: [
              {
                label: '${fileName}',
                type: 'button',
                level: 'link',
                linkWithoutPadding: true,
                actionType: 'ajax',
                selfLoading: true,
                api: {
                  method: 'get',
                  responseType: 'blob',
                  url: apiCaseCloseFileDownload,
                  data: {
                    fileIdEn: '${fileIdEn}',
                  },
                  adaptor: (payload, res) => {
                    const isSuccess = res?.status === 200;
                    isSuccess && fileDownload(res);
                    return {
                      status: isSuccess ? 0 : 1,
                      data: {},
                      msg: isSuccess ? '下载成功' : '下载失败',
                    };
                  },
                },
              },
            ],
          },
        ],
      },
    ],
  },
  actions: [],
});
