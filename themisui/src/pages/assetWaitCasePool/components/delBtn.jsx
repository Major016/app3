/* eslint-disable */
/**
 * 剔除操作
 */
import { HTTP_CODE } from '@/constant/httpCode';
const delBtn = (config = {}) => {
  return {
    type: 'button',
    label: '剔除',
    visibleOn: '${DELETE}',
    ...config,
    actionType: 'ajax',
    reload: 'none' /** 不加载crud，防止二次加载 */,
    api: {
      url: '${window:CONTEXT_PATH}asset/wait/case/eliminate/count',
      method: 'post',
      data: {
        formValues: '${formValues}',
      },
      adaptor: (payload, res) => {
        const status = Number(res?.code);
        return {
          data: {
            delResObj: res.data || {},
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
    feedback: {
      title: '剔除',
      size: 'lg',
      body: [
        {
          type: 'alert',
          body: '确定剔除这批案件么？剔除后将无法继续出让！',
          level: 'info',
          showIcon: true,
        },
        {
          type: 'form',
          title: '',
          api: {
            url: '${window:CONTEXT_PATH}asset/wait/case/eliminate',
            method: 'post',
            data: {
              formValues: '${formValues}',
              delResObj: '${delResObj}',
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
              const { formValues, delResObj } = data || {};
              return {
                ...api,
                data: { ...formValues, ...delResObj },
              };
            },
          },
          actions: [],
          body: [
            {
              type: 'group',
              body: [
                /** 资产总额 存在时展示 */
                {
                  type: 'static-number',
                  label: '资产总额',
                  name: 'delResObj.totalUnpaidAmt',
                  kilobitSeparator: true,
                  affix: '（元）',
                  precision: 2,
                  visibleOn: '${ISTYPE(delResObj.totalUnpaidAmt, "number")}',
                },
                /** 资产总额 不存在时展示 */
                {
                  type: 'static',
                  label: '资产总额',
                  name: 'delResObj.totalUnpaidAmt',
                  visibleOn: '${!ISTYPE(delResObj.totalUnpaidAmt, "number")}',
                },
                /** 债转本金总额 存在时展示 */
                {
                  type: 'static-number',
                  label: '债转本金总额',
                  name: 'delResObj.totalUnpaidPrincipal',
                  kilobitSeparator: true,
                  affix: '（元）',
                  precision: 2,
                  visibleOn:
                    '${ISTYPE(delResObj.totalUnpaidPrincipal, "number")}',
                },
                /** 债转本金总额 不存在时展示 */
                {
                  type: 'static',
                  label: '债转本金总额',
                  name: 'delResObj.totalUnpaidPrincipal',
                  visibleOn:
                    '${!ISTYPE(delResObj.totalUnpaidPrincipal, "number")}',
                },
              ],
            },
            {
              type: 'group',
              body: [
                {
                  type: 'input-text',
                  name: 'delResObj.customerCount',
                  label: '客户数',
                  static: true,
                },
                {
                  type: 'input-text',
                  name: 'delResObj.caseCount',
                  label: '资产笔数',
                  static: true,
                },
              ],
            },
          ],
        },
      ],
    },
  };
};

export default delBtn;
