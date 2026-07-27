import './index.less';

import { addRule, render as amisRender } from '@dataseed/amis';
import { useMount } from 'ahooks';
import { Button, message } from 'antd';
import { useState } from 'react';
import { history, useLocation, useOutletContext } from 'umi';

import FragmentUpload from '@/components/fragmentUpload';
import { dayjsDate } from '@/utils/dayJs';
import { fileDownload } from '@/utils/fileDownload';

import { attachmentDownload } from '../../statementOfAccount/service';
import {
  NUM_CAPITAL,
  supplierStatusOptions,
  supplierTypeOptions,
} from '../constant';
import { getSupplier, getSupplierDetails } from '../service';
import {
  AccountTable,
  AddContactModal,
  ContactsTable,
} from './components/pageJson.jsx';

const Supplier = () => {
  const [detailInfo, setDetailInfo] = useState({});
  const { env } = useOutletContext();
  const { search } = useLocation();

  const searchParams = new URLSearchParams(search);
  const type = searchParams.get('type');
  const supplierCode = searchParams.get('supplierCode');
  const id = searchParams.get('id');

  const getSupplierDetailsReq = async (v) => {
    const res = await getSupplierDetails({ supplierId: v });

    if (res.code === 200) {
      setDetailInfo(res.data);
    }
  };

  const getSupplierReq = async () => {
    const res = await getSupplier(supplierCode);

    if (res.code === 200) {
      const { basicInfo = {}, attachmentsInfoList: attachmentReq = [] } =
        res.data;
      const { remark } = basicInfo;
      delete basicInfo.remark;

      const newAttachmentReq = attachmentReq.map((item) => ({
        status: 'done',
        name: item.fileName,
        response: {
          status: 200,
          data: {
            ...item,
          },
        },
        ...item,
      }));
      setDetailInfo({
        ...res.data,
        ...basicInfo,
        admissionDate: dayjsDate(basicInfo.admissionDate),
        supplierRemark: remark,
        supplierName: basicInfo.supplierFullName,
        attachmentReq: newAttachmentReq,
      });
    }
  };

  const handleClickDownloadFile = async ({ ossUrl }) => {
    try {
      const res = await attachmentDownload({ ossUrl });
      fileDownload(res);
    } catch (error) {
      if (error?.data?.type === 'application/json') {
        const reader = new FileReader();
        reader.readAsText(error.data, 'utf-8');
        reader.onload = function () {
          const errData = JSON.parse(reader?.result);
          message.error(errData?.message || '操作失败!');
        };
      } else {
        message.error(error?.data?.message || '操作失败!');
      }
    }
  };

  useMount(() => {
    if (type !== 'add') {
      getSupplierReq(supplierCode);
    }
  });

  addRule('capitalFn', (values, value) => {
    if (value && !NUM_CAPITAL.test(value)) {
      return {
        error: true,
        msg: '请输入数字，支持小数点后四位',
      };
    } else if (value && Number(value) <= 0) {
      return {
        error: true,
        msg: '请输入大于0数值',
      };
    }
    return true;
  });

  const typeMap = {
    add: {
      title: '新增',
      url: '/collectionmeasure/fee/supplier/add',
      method: 'post',
    },
    edit: {
      title: '修改',
      url: '/collectionmeasure/fee/supplier/update',
      method: 'put',
    },
  };
  const url = typeMap[type]?.url;
  const method = typeMap[type]?.method;
  const isView = type === 'view';

  const supplierShortNameValidate = () => {
    let obj = {};
    if (!isView) {
      obj = {
        validateOnChange: true,
        validateApi: {
          method: 'get',
          url: '/collectionmeasure/fee/supplier/checkSupplier',
          sendOn:
            "${supplierShortName !== '' && supplierShortName !== undefined }",
          data: {
            id: '${id|default:undefined}',
            supplierShortName: '${supplierShortName}',
          },

          adaptor: (payload, res) => {
            const status = Number(res?.code);
            const isRepeat = payload;
            return {
              status: status === 200 && isRepeat ? 422 : status,
              errors: '供应商简称重复',
            };
          },
        },
      };
    }
    return obj;
  };

  return (
    <div className="supplierManageAction">
      {amisRender(
        {
          type: 'page',
          data: {
            contactInfo: [],
            accountInfo: [],
            id,
            ...detailInfo,
          },
          body: [
            {
              type: 'form',
              title: '',
              id: 'add_supplier_form',
              mode: 'horizontal',
              labelWidth: 120,
              api: {
                url,
                method,
                data: {
                  supplierBasicInfo: {
                    supplierFullName: '${supplierFullName}',
                    supplierCode: '${supplierCode}',
                    socialCreditCode: '${socialCreditCode}',
                    supplierStatus: '${supplierStatus}',
                    supplierType: "${SPLIT(supplierType,',')}",
                    supplierShortName: '${supplierShortName}',
                    registeredCapital: '${registeredCapital}',
                    staff: '${staff}',
                    admissionDate: '${admissionDate}',
                    supplierAddress: '${supplierAddress}',
                    remark: '${supplierRemark}',
                  },
                  contactInfo: '${contactInfo}',
                  accountInfoReq: '${accountInfo}',
                  attachmentReq:
                    '${ARRAYMAP(attachmentReq, item => ({ ossUrl: item.ossUrl, fileName: item.fileName }))}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);
                  const newStatus = status === 200 ? 0 : status;
                  if (newStatus === 0) {
                    history.push('/supplierManage');
                  }
                  return {
                    status: newStatus,
                    msg: res.message,
                  };
                },
              },
              body: [
                {
                  type: 'fieldSet',
                  title: '基本信息',
                  body: [
                    {
                      type: 'group',
                      body: [
                        {
                          disabled: type !== 'add',
                          type: 'select',
                          name: 'supplierName',
                          label: '供应商名称',
                          placeholder: '请选择',
                          required: true,
                          searchable: true,
                          onChange(v) {
                            getSupplierDetailsReq(v);
                          },
                          source:
                            type === 'add'
                              ? {
                                  method: 'post',
                                  url: '/collectionmeasure/fee/supplier/suppliers',
                                  adaptor: (payload) =>
                                    payload?.list?.map((item) => ({
                                      value: item.supplierId,
                                      label: item.supplierName,
                                    })),
                                }
                              : '${supplierNameList}',
                          autoComplete: {
                            method: 'post',
                            url: '/collectionmeasure/fee/supplier/suppliers',
                            data: {
                              supplierName: '${term}',
                            },
                            adaptor: (payload) => {
                              const temp =
                                payload?.list?.map((item) => ({
                                  value: item.supplierId,
                                  label: item.supplierName,
                                })) || [];
                              return {
                                status: 0,
                                data: {
                                  options: [...temp],
                                },
                              };
                            },
                          },
                          onEvent: {
                            change: {
                              actions: [
                                {
                                  actionType: 'setValue',
                                  componentId: 'add_supplier_form',
                                  args: {
                                    value: {
                                      supplierCode:
                                        '${event.data.selectedItems.supplierCode}',
                                      supplierType:
                                        '${event.data.selectedItems.supplierType}',
                                      supplierFullName:
                                        '${event.data.selectedItems.supplierName}',
                                    },
                                  },
                                },
                              ],
                            },
                          },
                          columnRatio: 4,
                        },
                        {
                          disabled: true,
                          type: 'input-text',
                          name: 'supplierCode',
                          label: '供应商编码',
                          placeholder: '请输入',
                          columnRatio: 4,
                        },
                        {
                          disabled: true,
                          type: 'input-text',
                          name: 'socialCreditCode',
                          label: '统一社会信用代码',
                          placeholder: '请输入',
                          columnRatio: 4,
                        },
                        {
                          disabled: isView,
                          type: 'select',
                          name: 'supplierStatus',
                          label: '供应商状态',
                          placeholder: '请选择',
                          required: true,
                          columnRatio: 4,
                          options: supplierStatusOptions,
                        },
                        {
                          disabled: isView,
                          type: 'select',
                          name: 'supplierType',
                          label: '供应商类型',
                          placeholder: '请选择',
                          multiple: true,
                          required: true,
                          columnRatio: 4,
                          options: supplierTypeOptions,
                        },
                        {
                          disabled: isView,
                          type: 'input-text',
                          name: 'supplierShortName',
                          label: '供应商简称',
                          placeholder: '请输入',
                          required: true,
                          showCounter: true,
                          maxLength: 50,
                          columnRatio: 4,
                          ...supplierShortNameValidate(),
                        },
                        {
                          disabled: isView,
                          type: 'input-text',
                          name: 'registeredCapital',
                          label: '注册资金',
                          placeholder: '请输入',
                          maxLength: 20,
                          columnRatio: 4,
                          suffix: '万元',
                          validateOnChange: true,
                          validations: {
                            capitalFn: true,
                          },
                        },
                        {
                          disabled: isView,
                          type: 'input-text',
                          name: 'staff',
                          label: '经办人',
                          placeholder: '请输入',
                          showCounter: true,
                          maxLength: 100,
                          columnRatio: 4,
                        },
                        {
                          disabled: isView,
                          type: 'ds-date-picker',
                          name: 'admissionDate',
                          label: '准入日期',
                          format: 'YYYY-MM-DD',
                          placeholder: '请输入',
                          columnRatio: 4,
                        },
                        {
                          disabled: isView,
                          type: 'input-text',
                          name: 'supplierAddress',
                          label: '供应商地址',
                          placeholder: '请输入',
                          showCounter: true,
                          maxLength: 200,
                          columnRatio: 12,
                        },
                        {
                          disabled: isView,
                          type: 'textarea',
                          name: 'supplierRemark',
                          label: '备注',
                          placeholder: '请输入',
                          showCounter: true,
                          maxLength: 1000,
                          columnRatio: 12,
                        },
                      ],
                    },
                  ],
                },
                {
                  type: 'fieldSet',
                  title: '联系人信息',
                  body: [
                    {
                      type: 'crud',
                      source: '$contactInfo',
                      primaryField: '',
                      syncLocation: false,
                      alwaysShowPagination: false,
                      columns: ContactsTable(setDetailInfo, type),
                      headerToolbar:
                        type === 'view'
                          ? []
                          : [
                              {
                                type: 'button',
                                label: '新增',
                                level: 'primary',
                                actionType: 'dialog',
                                dialog: AddContactModal(setDetailInfo),
                              },
                            ],
                    },
                  ],
                },
                {
                  type: 'fieldSet',
                  title: '账户信息',
                  body: [
                    {
                      type: 'crud',
                      source: '$accountInfo',
                      className: 'accountInfoTable',
                      syncLocation: false,
                      alwaysShowPagination: false,
                      columns: AccountTable(),
                    },
                  ],
                },
                {
                  type: 'fieldSet',
                  title: '供应商材料',
                  body: [
                    {
                      label: '材料',
                      type: 'custom',
                      name: 'attachmentReq',
                      asFormItem: true,
                      description: isView
                        ? null
                        : '支持上传格式.rar、.zip、.xls、.xlsx、.csv、.ppt、.pptx、.pdf、.doc、.docx，单个文件大小不超过200M',
                      component: ({ data, onChange, ...rest }) => {
                        const formatValue = (ret = {}) => {
                          const retSuccess = ret.fileList?.filter(
                            (item) =>
                              item.status === 'done' &&
                              item.response?.status === 200,
                          );
                          const retFormat = retSuccess.map((item) => ({
                            ...item,
                            ...item.response.data,
                          }));
                          return retFormat;
                        };

                        const uploadEl =
                          data.socialCreditCode || type === 'add' ? (
                            <FragmentUpload
                              isDownload
                              acceptType={[
                                '.rar',
                                '.zip',
                                '.xls',
                                '.xlsx',
                                '.csv',
                                '.pdf',
                                '.ppt',
                                '.pptx',
                                '.doc',
                                '.docx',
                              ]}
                              value={data?.attachmentReq}
                              uploadType={1}
                              onChange={onChange}
                              formatValue={formatValue}
                              handleClickDownload={handleClickDownloadFile}
                            />
                          ) : null;

                        const fileListEl =
                          data?.attachmentReq?.map((item, index) => {
                            return (
                              <>
                                <Button
                                  disabled={false}
                                  onClick={() => {
                                    handleClickDownloadFile(item);
                                  }}
                                  key={index}
                                  type="link"
                                >
                                  {item.fileName}
                                </Button>
                                <br />
                              </>
                            );
                          }) || null;

                        return isView ? fileListEl : uploadEl;
                      },
                    },
                  ],
                },
              ],
              actions: [
                {
                  label: '返回',
                  type: 'button',
                  actionType: isView ? null : 'dialog',
                  onClick() {
                    if (isView) {
                      history.back();
                    }
                  },
                  dialog: {
                    title: '提示',
                    body: '返回之后数据将被清除，是否继续？',
                    actions: [
                      {
                        type: 'button',
                        label: '取消',
                        actionType: 'close',
                      },
                      {
                        type: 'button',
                        label: '确认',
                        level: 'primary',
                        onClick(e, data) {
                          history.back();
                        },
                      },
                    ],
                  },
                },
                type !== 'view'
                  ? {
                      type: 'submit',
                      label: '保存',
                      level: 'primary',
                    }
                  : {},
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

export default Supplier;
