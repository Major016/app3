/* eslint-disable */
import { tagStatus } from '@/pages/allCasePool/constant';
import {
  eliminateCountUrl,
  exportAllAsset,
  getSendMsgCountUrl,
  getTagCountUrl,
  listApi,
} from '@/services/assetAllCasePoolService';
import { getSubjectUrl } from '@/services/assetBatchList';
import { clearUrlParams } from '@/utils';
import { fileDownload } from '@/utils/fileDownload';
import { setStorageKey } from '@/utils/index';
import { toast } from '@dataseed/amis';
import { generateCommonPage, getBasicListSchemaV2 } from '@dataseed/amis-utils';
import { history } from 'umi';
import { removeDialog, sendMsgDialog, tagDialog } from '.';
import {
  caseStatusOptions,
  commonBatchParam,
  commonParam,
  isNoSearchExp,
  searchFields,
} from '../constant';

export const crudJson = () => {
  /**
   * @description: 导出全部
   * @param {*} params 筛选条件
   * @return {*}
   */
  const exportAllCase = async (params) => {
    try {
      const res = await exportAllAsset(params);
      fileDownload(res);
    } catch (error) {
      console.log(error);
      toast.error(error?.message || '导出失败');
    }
  };

  return generateCommonPage({
    id: 'rootPage',
    data: {
      isNoSearch: isNoSearchExp,
      formValues: {},
    },
    type: 'page',
    body: getBasicListSchemaV2({
      api: {
        url: listApi,
        method: 'post',
        data: {
          ...searchFields,
          pageNum: '${page}',
          pageSize: '${perPage}',
        },
        requestAdaptor(api) {
          for (const item in api.data) {
            if (api.data[item] === '' || !api.data[item]) {
              api.data[item] = undefined;
            }
          }
          console.log(api, 'api');
          return api;
        },
        adaptor: (resData) => {
          return {
            items: resData?.list || [],
            count: resData?.total || 0,
          };
        },
      },
      filterFormAdvanceSearchAble: true,
      filter: {
        title: '',
        onEvent: {
          change: {
            actions: [
              {
                actionType: 'setValue',
                componentId: 'rootPage',
                args: {
                  value: {
                    formValues: searchFields,
                    isNoSearch: isNoSearchExp,
                  },
                },
              },
            ],
          },
        },
        body: [
          {
            type: 'input-text',
            name: 'batchNo',
            label: '资产包批次号',
            placeholder: '输入资产包批次号',
            clearable: true,
          },
          {
            type: 'input-tag',
            name: 'orderNos',
            label: '订单号',
            placeholder: '支持一次性查询多条，每条数据一行',
            clearable: true,
            columnRatio: 4,
            separator: ' ',
            enableBatchAdd: true,
            maxTagCount: 1,
            max: 500,
            overflowTagPopover: {
              title: '',
              placement: 'bottom',
            },
          },
          {
            clearable: true,
            type: 'input-tag',
            name: 'uid',
            label: 'uid',
            placeholder: '支持一次性查询多条，每条数据一行',
            separator: ' ',
            enableBatchAdd: true,
            maxTagCount: 1,
            max: 500,
            overflowTagPopover: {
              title: '',
              placement: 'bottom',
            },
          },
          {
            type: 'input-text',
            name: 'customerName',
            label: '客户姓名',
            clearable: true,
            placeholder: '输入客户姓名',
          },
          {
            type: 'input-text',
            name: 'companyShortName',
            label: '公司简称',
            placeholder: '输入公司简称',
            clearable: true,
          },
          {
            clearable: true,
            type: 'select',
            name: 'caseStatus',
            label: '案件状态',
            options: caseStatusOptions,
            placeholder: '选择案件状态',
            clearable: true,
          },
          {
            clearable: true,
            type: 'select',
            name: 'transferSubject',
            label: '债权主体',
            labelField: 'name',
            valueField: 'code',
            source: {
              method: 'get',
              url: getSubjectUrl,
            },
            placeholder: '选择债权主体',
            clearable: true,
          },
          {
            clearable: true,
            type: 'select',
            name: 'tagStatus',
            label: '打标状态',
            options: tagStatus,
            placeholder: '选择打标状态',
            clearable: true,
          },
          {
            type: 'ds-date-range-picker',
            name: 'packetTime',
            label: '封包时间',
            clearable: true,
            showTime: true,
          },
          {
            type: 'ds-date-range-picker',
            name: 'soldTime',
            label: '出让时间',
            clearable: true,
            showTime: true,
          },
        ],
        actions: [
          {
            type: 'button',
            label: '重置',
            actionType: 'clear',
            onEvent: {
              click: {
                actions: [
                  {
                    actionType: 'setValue',
                    componentId: 'rootPage',
                    args: {
                      value: {
                        formValues: {},
                        isNoSearch: true,
                      },
                    },
                  },
                ],
              },
            },
            onClick: () => {
              /** 清除地址栏参数 */
              clearUrlParams();
            },
          },
          {
            type: 'button',
            label: '查询',
            level: 'primary',
            actionType: 'submit',
          },
        ],
      },
      headerToolbar: [
        {
          type: 'button',
          label: '打标',
          level: 'primary',
          disabledOn: '${isNoSearch}',
          actionType: 'ajax',
          api: {
            method: 'post',
            url: getTagCountUrl,
            data: commonBatchParam,
            adaptor: (resData) => {
              return {
                status: 0,
                data: {
                  tagInfo: resData || {},
                },
              };
            },
          },
          reload: 'none' /** 不加载crud，防止二次加载 */,
          feedback: tagDialog(true),
          visibleOn: '${TAG}',
        },
        {
          type: 'button',
          label: '剔除',
          disabledOn: '${!formValues.caseStatus}',
          actionType: 'ajax',
          api: {
            method: 'post',
            url: eliminateCountUrl,
            data: commonBatchParam,
            adaptor: (resData) => {
              return {
                status: 0,
                data: {
                  removeInfo: resData || {},
                },
              };
            },
          },
          reload: 'none' /** 不加载crud，防止二次加载 */,
          feedback: removeDialog(true),
          visibleOn: '${REMOVE}',
        },
        {
          type: 'button',
          label: '发送短信',
          disabledOn: '${!formValues.batchNo}',
          actionType: 'ajax',
          api: {
            method: 'post',
            url: getSendMsgCountUrl,
            data: commonBatchParam,
            adaptor: (resData) => {
              return {
                status: 0,
                data: {
                  msgInfo: resData || {},
                },
              };
            },
          },
          reload: 'none' /** 不加载crud，防止二次加载 */,
          feedback: sendMsgDialog(true),
          visibleOn: '${SEND}',
        },
        {
          type: 'button',
          label: '导出',
          disabledOn: '${isNoSearch}',
          onClick: (e, data) => {
            const { formValues } = data?.data || {};
            exportAllCase(formValues);
          },
          visibleOn: '${EXPORT}',
        },
      ],
      bulkActions: [],
      columns: [
        {
          name: 'batchNo',
          label: '资产包批次号',
          type: 'typography',
          text: '${batchNo}',
          ellipsis: {
            width: 150,
          },
        },
        {
          name: 'orderNo',
          label: '订单号',
        },
        {
          name: 'uid',
          label: 'uid',
          type: 'typography',
          text: '${uid}',
          ellipsis: {
            width: 150,
          },
        },
        {
          name: 'cusNam',
          label: '客户姓名',
        },
        {
          name: 'caseStatusDesc',
          label: '案件状态',
          width: 130,
        },
        {
          label: '封包时间',
          name: 'packetTime',
          width: 180,
        },
        {
          label: '出让时间',
          name: 'soldTime',
          width: 180,
        },
        {
          name: 'companyShortName',
          label: '公司简称',
          width: 120,
        },
        {
          name: 'subMai',
          label: '债权主体',
          width: 100,
        },
        {
          name: 'tagStatusDesc',
          label: '打标状态',
          width: 100,
        },
        {
          name: 'tagDesc',
          label: '打标说明',
          type: 'typography',
          text: '${tagDesc}',
          ellipsis: {
            width: 150,
            rows: 2,
          },
        },
        {
          name: 'bnkNam',
          label: '资方名称',
          width: 150,
        },
        {
          name: 'guaCmp',
          label: '担保公司',
          type: 'typography',
          text: '${guaCmp}',
          ellipsis: {
            width: 150,
          },
        },
        {
          name: 'prcAmt',
          label: '放款金额',
        },
        {
          name: 'ovdDay',
          label: '逾期天数',
        },
        {
          name: 'stgNum',
          label: '借款期限',
        },
        {
          name: 'payOffCnt',
          label: '已还期数',
        },
        {
          name: 'unpaidAmt',
          label: '剩余总额',
          // type: 'number',
          // precision: 2,
        },
        {
          name: 'lftRepPrc',
          label: '剩余本金',
        },
        {
          name: 'lftRepInt',
          label: '剩余利息',
        },
        {
          name: 'lftRepGuaFee',
          label: '剩余担保费',
        },
        {
          name: 'lftRepIts',
          label: '剩余罚息',
        },
        {
          name: 'lftRepLatFee',
          label: '剩余滞纳金',
        },
        {
          type: 'operation',
          label: '操作',
          fixed: 'right',
          width: 150,
          buttons: [
            {
              type: 'button',
              label: '查看',
              level: 'link',
              visibleOn: '${LOOK}',
              onClick: (e, data) => {
                setStorageKey('detailOrderNo', data.data.orderNo);
                setStorageKey(
                  'whenceRoute',
                  '/asset-case-manage/all-case-pool',
                );
                history.push(
                  `/asset-case-manage/all-case-pool/${data.data.orderNo}`,
                );
              },
            },
            {
              type: 'button',
              label: '打标',
              level: 'link',
              visibleOn:
                '${ARRAYSOME(["FAIL"], item => item === tagStatus) && TAG}',
              actionType: 'ajax',
              api: {
                method: 'post',
                url: getTagCountUrl,
                data: commonParam,
                adaptor: (resData) => {
                  return { tagInfo: resData || {} };
                },
              },
              reload: 'none' /** 不加载crud，防止二次加载 */,
              feedback: tagDialog(),
            },
            {
              type: 'button',
              label: '剔除',
              level: 'link',
              visibleOn:
                '${ARRAYSOME(["INIT", "WAIT_PACKET", "PACKET"], item => item === caseStatus) && REMOVE}',
              actionType: 'ajax',
              api: {
                method: 'post',
                data: commonParam,
                url: eliminateCountUrl,
                adaptor: (resData) => {
                  return {
                    removeInfo: resData || {},
                  };
                },
              },
              reload: 'none' /** 不加载crud，防止二次加载 */,
              feedback: removeDialog(),
            },
            {
              type: 'button',
              label: '发送短信',
              level: 'link',
              visibleOn:
                '${ARRAYSOME(["TO_SEND_TRANSFER_MSG"], item => item === caseStatus) && SEND}',
              actionType: 'ajax',
              api: {
                method: 'post',
                url: getSendMsgCountUrl,
                data: commonParam,
                adaptor: (resData) => {
                  return {
                    msgInfo: resData || {},
                  };
                },
              },
              reload: 'none' /** 不加载crud，防止二次加载 */,
              feedback: sendMsgDialog(),
            },
          ],
        },
      ],
    }),
  });
};
