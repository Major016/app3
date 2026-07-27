/* eslint-disable  */
import './index.less';

import { addRule, render as amisRender } from '@dataseed/amis';
import { message } from 'antd';
import { useEffect, useState } from 'react';
import { history, useOutletContext } from 'umi';

import { HTTP_CODE } from '@/constant/httpCode';
import { getStorageKey } from '@/utils/index';

import { companyGet } from './service';

const NUM = /^[a-zA-Z0-9]+$/;

const Edit = () => {
  const { env } = useOutletContext();
  const [isSubmit, setIsSubmit] = useState(false);
  const [detail, setDetail] = useState({});

  const reqCompanyGet = async () => {
    try {
      const companyCode = getStorageKey('detailCompanyCode');
      const res = await companyGet({ companyCode });
      if (res.code === HTTP_CODE.SUCCESS) {
        const {
          lawsuitMode,
          assignedSubjectType,
          assignedSubjectInfo,
          socialCreditCode,
        } = res.data;

        if (assignedSubjectType?.includes('SELF')) {
          const arr = assignedSubjectInfo?.filter(
            (item) => item.socialCreditCode !== socialCreditCode,
          );

          setDetail({
            ...res.data,
            lawsuitMode: lawsuitMode?.toString(),
            assignedSubjectType: assignedSubjectType?.toString(),
            assignedSubjectInfo:
              arr?.length > 0
                ? arr
                : [
                    {
                      fullName: '',
                      socialCreditCode: '',
                      legalRepresentative: '',
                      address: '',
                    },
                  ],
          });
        } else {
          setDetail({
            ...res.data,
            lawsuitMode: lawsuitMode?.toString(),
            assignedSubjectType: assignedSubjectType?.toString(),
            assignedSubjectInfo:
              assignedSubjectInfo?.length > 0
                ? assignedSubjectInfo
                : [
                    {
                      fullName: '',
                      socialCreditCode: '',
                      legalRepresentative: '',
                      address: '',
                    },
                  ],
          });
        }
      }
    } catch (error) {
      message.error(error?.message);
    }
  };

  addRule('socialCreditCodeValidate', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '这是必填项',
      };
    } else if (!NUM.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式',
      };
    }
    return true;
  });

  addRule('codeValidate', (values, value) => {
    if (!value) {
      return {
        error: true,
        msg: '这是必填项',
      };
    } else if (!NUM.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式',
      };
    }
    return true;
  });

  addRule('officeContactPhoneValidate', (values, value) => {
    const NUM_WITH_HYPHEN = /^[0-9-]+$/;
    if (value && !NUM_WITH_HYPHEN.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式',
      };
    }
    return true;
  });

  addRule('chinaNumAlphaValidate', (values, value) => {
    const CHINA_NUM_ALPHA = /^[\u4e00-\u9fa5a-zA-Z0-9]+$/;
    if (value && !CHINA_NUM_ALPHA.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式（中文、数字、字母）',
      };
    }
    return true;
  });

  addRule('chinaNumValidate', (values, value) => {
    const CHINA_NUM = /^[\u4e00-\u9fa50-9]+$/;
    if (value && !CHINA_NUM.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式（中文、数字）',
      };
    }
    return true;
  });

  addRule('numberOnlyValidate', (values, value) => {
    const NUM_ONLY = /^\d+$/;
    if (!value) {
      return {
        error: true,
        msg: '这是必填项',
      };
    } else if (!NUM_ONLY.test(value)) {
      return {
        error: true,
        msg: '请输入正确的格式（只可输入数字）',
      };
    }
    return true;
  });

  useEffect(() => {
    reqCompanyGet();
  }, []);

  const title = (text) => {
    return {
      type: 'html',
      visibleOn: '',
      html: `<h4 style="margin-bottom: 20px;margin-right: 10px;font-size: 16px;font-weight: 500;">${text}</h4>`,
    };
  };
  const title2 = (text) => {
    return {
      type: 'html',
      visibleOn: '${type === "ASSET"}',
      html: `<h4 style="margin-bottom: 20px;margin-right: 10px;font-size: 16px;font-weight: 500;">${text}</h4>`,
    };
  };

  return (
    <div className="lawCompanyManageEdit">
      {amisRender(
        {
          type: 'page',
          data: {
            ...detail,
            isSubmit,
          },
          body: [
            {
              type: 'form',
              title: '',
              id: 'formID',
              mode: 'horizontal',
              horizontal: {
                leftFixed: 'md',
              },
              api: {
                sendOn: '${isSubmit}',
                url: '${window:CONTEXT_PATH}company/update',
                method: 'post',
                data: {
                  companyCode: '${companyCode}',
                  type: '${type}',
                  socialCreditCode: '${socialCreditCode}',
                  legalRepresentative: '${legalRepresentative}',
                  fullName: '${fullName}',
                  address: '${address}',
                  lawsuitMode: "${SPLIT(lawsuitMode, ',')}",
                  assignedSubjectType: "${SPLIT(assignedSubjectType, ',')}",
                  assignedSubjectInfo: '${assignedSubjectInfo}',
                  officialTel: '${officialTel}',
                  coprRepmtAcc: '${coprRepmtAcc}',
                },
                requestAdaptor(api) {
                  const newData = JSON.parse(JSON.stringify(api.data));
                  const {
                    lawsuitMode,
                    fullName,
                    address,
                    legalRepresentative,
                    socialCreditCode,
                    assignedSubjectInfo,
                    assignedSubjectType,
                    officialTel,
                    coprRepmtAcc,
                  } = newData;

                  if (
                    lawsuitMode &&
                    !lawsuitMode.some((item) =>
                      [
                        'DEBT_FOR_DEBT',
                        'ASSET_DISPOSAL',
                        'DEBT_FOR_ARB',
                      ].includes(item),
                    )
                  ) {
                    // 业务模式里如果只是代理诉讼和代理仲裁，则清空案件类型
                    newData.assignedSubjectType = undefined;
                    newData.assignedSubjectInfo = undefined;
                  } else if (
                    assignedSubjectType &&
                    assignedSubjectType.length === 1 &&
                    assignedSubjectType.includes('SELF')
                  ) {
                    const arr = [];
                    const obj = {
                      fullName,
                      address,
                      socialCreditCode,
                      legalRepresentative,
                    };
                    arr.push(obj);
                    newData.assignedSubjectInfo = arr;
                  } else if (
                    assignedSubjectType &&
                    assignedSubjectType.length === 2 &&
                    assignedSubjectType.includes('SELF')
                  ) {
                    const arr = assignedSubjectInfo;
                    const obj = {
                      fullName,
                      address,
                      socialCreditCode,
                      legalRepresentative,
                    };
                    arr.push(obj);
                    newData.assignedSubjectInfo = arr;
                  }

                  return {
                    ...api,
                    data: { ...newData, officialTel, coprRepmtAcc },
                  };
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  if (status === HTTP_CODE.SUCCESS) {
                    const route = getStorageKey('returnRoute');
                    history.push(route);
                  }
                  return {
                    status: status === HTTP_CODE.SUCCESS ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      columnRatio: 4,
                      clearable: true,
                      label: '组织机构',
                      type: 'select',
                      name: 'dept',
                      multiple: true,
                      source: '${dept}',
                    },
                  ],
                },
                title('基础信息'),
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '公司简称',
                      type: 'input-text',
                      name: 'shortName',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '公司代码',
                      type: 'input-text',
                      name: 'companyCode',
                    },
                    {
                      required: true,
                      clearable: true,
                      label: '公司类型',
                      type: 'select',
                      name: 'type',
                      value: 'LAWSUIT',
                      options: [
                        {
                          label: '诉讼',
                          value: 'LAWSUIT',
                        },
                        {
                          label: '资处',
                          value: 'ASSET',
                        },
                      ],
                      onEvent: {
                        change: {
                          actions: [
                            {
                              actionType: 'setValue',
                              componentName: 'lawsuitMode',
                              args: {
                                value: 'ASSET_DISPOSAL',
                              },
                              /** 当选中资处时执行 */
                              expression: '${event.data.value === "ASSET"}',
                            },
                            {
                              actionType: 'setValue',
                              componentName: 'lawsuitMode',
                              args: {
                                value: 'DEBT_FOR_DEBT,PROXY',
                              },
                              /** 当选中非资处时执行 */
                              expression: '${event.data.value !== "ASSET"}',
                            },
                          ],
                        },
                      },
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      minLength: 18,
                      maxLength: 18,
                      label: '统一社会信用代码',
                      type: 'input-text',
                      name: 'socialCreditCode',
                      validateOnChange: true,
                      validations: {
                        socialCreditCodeValidate: true,
                      },
                    },
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 10,
                      label: '法人代表',
                      type: 'input-text',
                      name: 'legalRepresentative',
                    },
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 50,
                      label: '公司名称',
                      type: 'input-text',
                      name: 'fullName',
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '开始作业时间',
                      type: 'input-text',
                      name: 'startWork',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '状态',
                      name: 'status',
                      type: 'select',
                      options: [
                        {
                          label: '启用',
                          value: 'ENABLED',
                        },
                        {
                          label: '禁用',
                          value: 'DISABLED',
                        },
                      ],
                    },
                    {
                      required: true,
                      clearable: true,
                      showCounter: true,
                      maxLength: 100,
                      label: '公司地址',
                      type: 'input-text',
                      name: 'address',
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      clearable: true,
                      maxLength: 12,
                      label: '官方联系电话',
                      type: 'input-text',
                      name: 'officialTel',
                      placeholder: '仅支持输入数字和-，最大12位',
                      validateOnChange: true,
                      validations: {
                        officeContactPhoneValidate: true,
                      },
                      visibleOn: '${type === "ASSET"}',
                      columnRatio: 4,
                    },
                  ],
                },
                title('联系人信息'),
                {
                  type: 'group',
                  body: [
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '联系人姓名',
                      type: 'input-text',
                      name: 'contactName',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '联系人电话',
                      type: 'input-text',
                      name: 'contactPhone',
                    },
                    {
                      disabled: true,
                      required: true,
                      clearable: true,
                      label: '联系人邮箱',
                      type: 'input-text',
                      name: 'contactEmail',
                    },
                  ],
                },
                title2('对公还款账号'),
                {
                  type: 'group',
                  visibleOn: '${type === "ASSET"}',
                  body: [
                    {
                      type: 'combo',
                      name: 'coprRepmtAcc',
                      label: false,
                      multiple: true,
                      items: [
                        {
                          required: true,
                          name: 'accountName',
                          label: '账户名称',
                          maxLength: 50,
                          placeholder: '请输入',
                          type: 'input-text',
                          validateOnChange: true,
                          validations: {
                            chinaNumAlphaValidate: true,
                          },
                        },
                        {
                          required: true,
                          name: 'openBank',
                          label: '开户银行',
                          maxLength: 50,
                          placeholder: '请输入',
                          type: 'input-text',
                          validateOnChange: true,
                          validations: {
                            chinaNumValidate: true,
                          },
                        },
                        {
                          required: true,
                          name: 'accountNumber',
                          maxLength: 20,
                          label: '银行账号',
                          placeholder: '请输入',
                          type: 'input-text',
                          validateOnChange: true,
                          validations: {
                            numberOnlyValidate: true,
                          },
                        },
                      ],
                    },
                  ],
                },
                title('业务信息'),
                {
                  type: 'group',
                  body: [
                    {
                      required: true,
                      label: '业务模式',
                      name: 'lawsuitMode',
                      type: 'checkboxes',
                      options: [
                        {
                          label: '债转诉讼',
                          value: 'DEBT_FOR_DEBT',
                          visibleOn: '${type !== "ASSET"}',
                        },
                        {
                          label: '代理诉讼',
                          value: 'PROXY',
                          visibleOn: '${type !== "ASSET"}',
                        },
                        {
                          label: '资产处置',
                          value: 'ASSET_DISPOSAL',
                          visibleOn: '${type === "ASSET"}',
                        },
                        {
                          label: '债转仲裁',
                          value: 'DEBT_FOR_ARB',
                          visibleOn: '${type !== "ASSET"}',
                        },
                        {
                          label: '代理仲裁',
                          value: 'PROXY_ARB',
                          visibleOn: '${type !== "ASSET"}',
                        },
                      ],
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      required: true,
                      // 资处的业务模式只有勾选资产配置才会有受让主体，诉讼的业务模式只要勾选了债转诉讼或债转仲裁才会受让主体
                      visibleOn:
                        "${lawsuitMode && ARRAYSOME(SPLIT(lawsuitMode, ','),item=>ARRAYINCLUDES(['ASSET_DISPOSAL', 'DEBT_FOR_DEBT', 'DEBT_FOR_ARB'], item))}",
                      label: '受让主体',
                      name: 'assignedSubjectType',
                      type: 'checkboxes',
                      options: [
                        {
                          label: '本公司',
                          value: 'SELF',
                        },
                        {
                          label: '其他主体',
                          value: 'OTHER',
                        },
                      ],
                    },
                  ],
                },
                {
                  type: 'group',
                  body: [
                    {
                      required: true,
                      // 资处的业务模式包含资产处置且受让主体包含其他主体的，才展示表格   诉讼的业务模式包含债转的，且受让主体包含其他主体的，才展示表格
                      visibleOn:
                        "${(assignedSubjectType === 'OTHER' || assignedSubjectType === 'SELF,OTHER' || assignedSubjectType === 'OTHER,SELF') && lawsuitMode && ARRAYSOME(SPLIT(lawsuitMode, ','),item=>ARRAYINCLUDES(['ASSET_DISPOSAL', 'DEBT_FOR_DEBT', 'DEBT_FOR_ARB'], item))}",
                      type: 'input-table',
                      name: 'assignedSubjectInfo',
                      label: '',
                      needConfirm: false,
                      addable: true,
                      removable: true,
                      minLength: 1,
                      columns: [
                        {
                          required: true,
                          clearable: true,
                          showCounter: true,
                          maxLength: 50,
                          label: '公司名称',
                          name: 'fullName',
                          type: 'input-text',
                        },
                        {
                          required: true,
                          clearable: true,
                          showCounter: true,
                          minLength: 18,
                          maxLength: 18,
                          label: '统一社会信用代码',
                          name: 'socialCreditCode',
                          type: 'input-text',
                          validateOnChange: true,
                          validations: {
                            codeValidate: true,
                          },
                        },
                        {
                          required: true,
                          clearable: true,
                          showCounter: true,
                          maxLength: 10,
                          label: '法人代表',
                          name: 'legalRepresentative',
                          type: 'input-text',
                        },
                        {
                          required: true,
                          clearable: true,
                          showCounter: true,
                          maxLength: 100,
                          label: '公司地址',
                          name: 'address',
                          type: 'input-text',
                        },
                      ],
                    },
                  ],
                },
              ],
              actions: [
                {
                  level: 'primary',
                  type: 'submit',
                  label: '保存',
                  onClick: (e, data) => {
                    const { socialCreditCode, assignedSubjectInfo } = data.data;

                    const copyArr = JSON.parse(
                      JSON.stringify(assignedSubjectInfo),
                    );
                    copyArr.push({ socialCreditCode });
                    const newArr = copyArr.map((item) => item.socialCreditCode);
                    const isRepeat = newArr.some(
                      (item, index, arr) => arr.indexOf(item) !== index,
                    );

                    setIsSubmit(!isRepeat);
                    if (isRepeat) {
                      message.error('添加的受让主体不能与本公司一致！');
                    }
                  },
                },
                {
                  type: 'reset',
                  label: '取消',
                  onClick: () => {
                    const route = getStorageKey('returnRoute');
                    history.push(route);
                  },
                },
              ],
            },
          ],
        },
        {
          data: {},
        },
        env,
      )}
    </div>
  );
};

export default Edit;
