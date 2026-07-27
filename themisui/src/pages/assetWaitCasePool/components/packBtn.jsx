/* eslint-disable */
/**
 * 打包
 */
import { HTTP_CODE } from '@/constant/httpCode';

const packBtn = (config = {}) => {
  return {
    type: 'button',
    primary: true,
    visibleOn: '${PACKET}',
    label: '打包',
    ...config,
    actionType: 'ajax',
    api: {
      url: '${window:CONTEXT_PATH}asset/case/packet/count',
      method: 'post',
      data: {
        formValues: '${formValues}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          data: {
            packetResObj: res.data || {},
          },
          status: 0,
        };
      },
      requestAdaptor(api) {
        const { data } = api;
        const formValues = data?.formValues || {};
        return {
          ...api,
          data: { ...formValues },
        };
      },
    },
    reload: 'none',
    feedback: {
      title: '打包',
      size: 'lg',
      id: 'packDialogId',
      body: [
        {
          type: 'alert',
          body: '确定将这批案件纳入资产包${batchNoTitle}中？',
          level: 'info',
          visibleOn: '${batchNoTitle}',
          showIcon: true,
        },
        {
          type: 'form',
          title: '',
          api: {
            url: '${window:CONTEXT_PATH}asset/case/packet',
            method: 'post',
            data: {
              formValues: '${formValues}',
              packetResObj: '${packetResObj}',
              packetBatchNo: '${packetBatchNo}',
            },
            adaptor: (payload, res) => {
              const status = Number(res?.code);
              return {
                status: status === HTTP_CODE.SUCCESS ? 0 : status,
                msg: res?.message,
              };
            },
            requestAdaptor(api) {
              const { data } = api;
              const { formValues, packetResObj, packetBatchNo } = data;
              return {
                ...api,
                data: {
                  ...formValues,
                  ...packetResObj,
                  packetBatchNo,
                },
              };
            },
          },
          actions: [],
          body: [
            {
              type: 'group',
              body: [
                {
                  type: 'input-text',
                  name: 'packetResObj.transferSubjectDesc',
                  label: '债权主体',
                  static: true,
                },
                /** 资产总额 存在时展示 */
                {
                  type: 'static-number',
                  label: '资产总额',
                  name: 'packetResObj.totalUnpaidAmt',
                  kilobitSeparator: true,
                  affix: '（元）',
                  precision: 2,
                  visibleOn: '${ISTYPE(packetResObj.totalUnpaidAmt, "number")}',
                },
                /** 资产总额 不存在时展示 */
                {
                  type: 'static',
                  label: '资产总额',
                  name: 'packetResObj.totalUnpaidAmt',
                  visibleOn:
                    '${!ISTYPE(packetResObj.totalUnpaidAmt, "number")}',
                },
              ],
            },
            {
              type: 'group',
              body: [
                /** 债转本金总额 存在时展示 */
                {
                  type: 'static-number',
                  label: '债转本金总额',
                  name: 'packetResObj.totalUnpaidPrincipal',
                  kilobitSeparator: true,
                  affix: '（元）',
                  precision: 2,
                  visibleOn:
                    '${ISTYPE(packetResObj.totalUnpaidPrincipal, "number")}',
                },
                /** 债转本金总额 不存在时展示 */
                {
                  type: 'static',
                  label: '债转本金总额',
                  name: 'packetResObj.totalUnpaidPrincipal',
                  visibleOn:
                    '${!ISTYPE(packetResObj.totalUnpaidPrincipal, "number")}',
                },
                {
                  type: 'input-text',
                  name: 'packetResObj.customerCount',
                  label: '客户数',
                  static: true,
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  type: 'input-text',
                  name: 'packetResObj.caseCount',
                  label: '资产笔数',
                  static: true,
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  type: 'select',
                  name: 'packetBatchNo',
                  label: '选择资产包',
                  placeholder: '请选择',
                  required: true,
                  source: {
                    method: 'get',
                    url: '${window:CONTEXT_PATH}asset/batch/select/list/wait',
                    data: {
                      transferSubject: '${packetResObj.transferSubject}',
                    },
                    adaptor: (payload, res) => {
                      const status = Number(res?.code);
                      let list = [];
                      if (res?.data) {
                        list = Object.entries(res?.data).map(
                          ([key, value]) => ({
                            label: key,
                            value: value,
                          }),
                        );
                      }
                      return {
                        data: list,
                        status: status === HTTP_CODE.SUCCESS ? 0 : status,
                        msg: res?.message,
                      };
                    },
                  },
                  onEvent: {
                    /**
                     * 当资产包改变时，将当前的value
                     * 赋值给dialog，展示在alert上
                     */
                    change: {
                      actions: [
                        {
                          componentId: 'packDialogId',
                          actionType: 'setValue',
                          args: {
                            value: {
                              batchNoTitle: '${event.data.value}',
                            },
                          },
                        },
                      ],
                    },
                  },
                },
              ],
            },
          ],
        },
      ],
    },
  };
};

export default packBtn;
