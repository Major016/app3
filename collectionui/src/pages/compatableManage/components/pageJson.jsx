/* eslint-disable */
import {
  Button,
  Form,
  Input,
  message,
  Modal,
  Select,
  Space,
  Table,
  Tooltip,
} from 'antd';
import { useCallback, useEffect, useMemo, useState } from 'react';

import {
  comparisonDetail,
  getTenantCodeOptions,
} from '@/service/compatableManageService';

import ChildModal from './childModal';

const NUM = /^[0-9]+$/;

const { TextArea } = Input;

export const PageForm = () => {
  return {
    title: '',
    body: [
      {
        type: 'group',
        mode: 'horizontal',
        body: [
          {
            type: 'input-text',
            name: 'comparisonName',
            label: '系数名称',
            clearable: true,
            placeholder: '请输入系数名称',
            columnRatio: 4,
          },
          {
            type: 'select',
            label: '业务线',
            name: 'tenantCode',
            clearable: true,
            columnRatio: 4,
            source: {
              method: 'get',
              url: '/collectionmeasure/badge/configure/get/user/tenantCode',
              adaptor: (payload) => {
                return payload?.map((item) => ({
                  value: item?.value,
                  label: item?.name,
                }));
              },
            },
          },
        ],
      },
    ],
    actions: [
      {
        type: 'submit',
        level: 'primary',
        label: '查 询',
      },
      {
        type: 'reset',
        label: '重 置',
      },
    ],
  };
};

export const PageTable = (dataProps) => {
  const { handleClickEdit, handleClickCopy, handleClickLook } = dataProps;

  return [
    {
      width: 200,
      name: 'comparisonName',
      label: '系数名称',
      type: 'tooltip-wrapper',
      content: '${comparisonName}',
      className: 'tooltipClass',
    },
    {
      name: 'tenantCodeDesc',
      label: '业务线',
    },
    {
      width: 200,
      name: 'remark',
      label: '备注',
      type: 'tooltip-wrapper',
      content: '${remark}',
      className: 'tooltipClass',
    },
    {
      width: 200,
      name: 'operator',
      label: '操作人',
    },
    {
      width: 200,
      name: 'operateTime',
      label: '操作时间',
    },
    {
      width: 200,
      align: 'center',
      type: 'operation',
      label: '操作',
      dropdownButton: {
        type: 'dropdown-button',
        level: 'link',
        hideCaret: true,
        trigger: 'click',
        closeOnClick: true,
      },
      buttons: [
        {
          visibleOn: '${LOOK}',
          type: 'button',
          label: '查看',
          level: 'link',
          onClick: async (event, props) => {
            const { comparisonCode } = props.data;
            try {
              const res = await comparisonDetail({ comparisonCode });
              if (res.code === 200) handleClickLook(res.data, comparisonCode);
            } catch (error) {
              message.error(error.message);
            }
          },
        },
        {
          visibleOn: '${EDIT}',
          type: 'button',
          label: '编辑',
          level: 'link',
          onClick: async (event, props) => {
            const { comparisonCode } = props.data;
            try {
              const res = await comparisonDetail({ comparisonCode });
              if (res.code === 200) handleClickEdit(res.data, comparisonCode);
            } catch (error) {
              message.error(error.message);
            }
          },
        },
        {
          visibleOn: '${COPY}',
          type: 'button',
          label: '复制',
          level: 'link',
          onClick: async (event, props) => {
            const { comparisonCode } = props.data;
            try {
              const res = await comparisonDetail({ comparisonCode });
              if (res.code === 200) handleClickCopy(res.data, comparisonCode);
            } catch (error) {
              message.error(error.message);
            }
          },
        },
        {
          visibleOn: '${DEL}',
          type: 'button',
          label: '删除',
          level: 'link',
          actionType: 'dialog',
          dialog: {
            title: '删除',
            body: {
              type: 'form',
              api: {
                url: '/collectionmeasure/comparison/delete',
                method: 'get',
                data: {
                  comparisonCode: '${comparisonCode}',
                },
                adaptor: (payload, res) => {
                  const status = Number(res?.code);

                  return {
                    status: status === 200 ? 0 : status,
                    msg: res?.message,
                  };
                },
              },
              body: [
                {
                  type: 'tpl',
                  tpl: '您是否要删除该数据?',
                },
              ],
            },
          },
        },
      ],
      toggled: true,
    },
  ];
};

const CoefficientTable = (props) => {
  const {
    titleType,
    compatableModalForm,
    coefficientData,
    handleClickDel,
    setCoefficientData,
  } = props;
  const [childVisible, setChildVisible] = useState(false);
  const [applyScope, setApplyScope] = useState({});
  const [isDisabled, setIsDisabled] = useState(false);

  const columns = useMemo(() => {
    const scopeChangeDiv = (record) => {
      if (record.key !== 'default') {
        return (
          <Space>
            <Form.Item
              name={`rangeMin${record.key}`}
              rules={[{ required: true, message: '请输入' }]}
              style={{ marginRight: 0, marginBottom: 0 }}
            >
              <Input style={{ width: 170 }} value={record.rangeMin} disabled />
            </Form.Item>
            <span style={{ marginLeft: 5, marginRight: 5 }}>——</span>
            <Form.Item
              name={`rangeMax${record.key}`}
              rules={[
                ({ getFieldValue }) => ({
                  validator(rule, value) {
                    if (!value) {
                      return Promise.reject(new Error('请输入'));
                    } else if (!NUM.test(value)) {
                      return Promise.reject(new Error('请输入数字'));
                    } else if (
                      Number(value) < getFieldValue(`rangeMin${record.key}`)
                    ) {
                      return Promise.reject(new Error('最大值不能小于最小值'));
                    }
                    return Promise.resolve();
                  },
                }),
              ]}
              style={{ marginRight: 0, marginBottom: 0 }}
            >
              <Input
                style={{ width: 170 }}
                value={record.rangeMax}
                disabled={titleType === 'LOOK'}
                onChange={(e) => {
                  handleRowMaxNum(e, record.key);
                }}
              />
            </Form.Item>
          </Space>
        );
      }
      if (record?.isAll === 'ALL') {
        return '全部';
      } else {
        return '其他';
      }
    };

    return [
      {
        title: (
          <div>
            <span style={{ color: '#FF4D50' }}>*</span> 适用范围
          </div>
        ),
        dataIndex: 'isAll',
        key: 'isAll',
        width: 500,
        align: 'center',
        render: (_, record) => <div>{scopeChangeDiv(record)}</div>,
      },
      {
        title: '操作',
        dataIndex: 'action',
        key: 'action',
        width: 500,
        align: 'center',
        render: (_, record) => (
          <>
            {titleType === 'LOOK' ? (
              <Space>
                <Button
                  type="link"
                  onClick={() => {
                    setChildVisible(true);
                    setApplyScope(record);
                    setIsDisabled(true);
                  }}
                >
                  查看
                </Button>
              </Space>
            ) : (
              <Space>
                <Button
                  type="link"
                  onClick={() => {
                    setChildVisible(true);
                    setApplyScope(record);
                    setIsDisabled(true);
                  }}
                >
                  查看
                </Button>
                <Button
                  type="link"
                  onClick={() => {
                    setChildVisible(true);
                    setApplyScope(record);
                    setIsDisabled(false);
                  }}
                >
                  编辑
                </Button>
                {record.key === 'default' || isDel(record.key) ? null : (
                  <Button
                    type="link"
                    onClick={() => {
                      handleClickDel(record.key);
                    }}
                  >
                    删除
                  </Button>
                )}
              </Space>
            )}
          </>
        ),
      },
    ];
  }, [coefficientData]);

  const isDel = (key) => {
    const curIndex = coefficientData.findIndex((v) => v.key === 'default');
    return key !== coefficientData[curIndex - 1]?.key;
  };

  const handleChildModalOk = useCallback(
    (childList, curRow) => {
      const list = JSON.parse(JSON.stringify(coefficientData));
      const fItem = list.find((item) => item.key === curRow.key);
      fItem.details = [...childList];
      setCoefficientData(list);
      setChildVisible(false);
    },
    [coefficientData],
  );

  const handleChildModalCancel = useCallback(() => {
    setChildVisible(false);
  }, []);

  const handleRowMaxNum = useCallback(
    (e, key) => {
      const list = JSON.parse(JSON.stringify(coefficientData));
      const curItem = list.find((item) => item.key === key);
      curItem.rangeMax = e.target.value;

      const curIteIndex = list.findIndex((item) => item.key === key);

      // 联动 当输入最大值，下一行最小值+1
      for (let index = curIteIndex; index < list.length - 1; index++) {
        if (list[index].rangeMax && list[index + 1].key !== 'default') {
          list[index + 1].rangeMin = +list[index].rangeMax + 1;
          compatableModalForm.setFieldValue(
            `rangeMin${list[index + 1].key}`,
            +list[index].rangeMax + 1,
          );
        }
      }

      setCoefficientData(list);
    },
    [coefficientData],
  );

  return (
    <div style={{ marginLeft: 66 }}>
      <Table
        pagination={false}
        bordered
        style={{ marginTop: '20px', marginLeft: '20px' }}
        columns={columns}
        dataSource={coefficientData}
      />
      {childVisible ? (
        <ChildModal
          isDisabled={isDisabled}
          childVisible={childVisible}
          applyScope={applyScope}
          handleChildModalOk={handleChildModalOk}
          handleChildModalCancel={handleChildModalCancel}
        />
      ) : null}
    </div>
  );
};

const CompatableModal = (props) => {
  const {
    compatableModalVisible,
    handleClickOk,
    handleClickCancel,
    echoData,
    titleType,
  } = props;

  const [compatableModalForm] = Form.useForm();
  const [tenantCodeOptions, setTenantCodeOptions] = useState([]);
  const [coefficientData, setCoefficientData] = useState([
    {
      key: 'default',
      ratioReorder: 1,
      isAll: 'ALL',
      rangeMin: '',
      rangeMax: '',
      details: [],
    },
  ]);
  const [inputTooltip, setInputTooltip] = useState('');

  useEffect(() => {
    // 拉取业务线选项
    (async () => {
      try {
        const res = await getTenantCodeOptions();
        const list = Array.isArray(res)
          ? res
          : Array.isArray(res?.data)
          ? res.data
          : [];
        const options = list.map((item) => ({
          value: item?.value,
          label: item?.name,
        }));
        setTenantCodeOptions(options);
      } catch (e) {
        message.error('获取业务线失败');
      }
    })();

    if (
      Object.keys(echoData).length !== 0 &&
      (titleType === 'EDIT' || titleType === 'COPY' || titleType === 'LOOK')
    ) {
      compatableModalForm.setFieldsValue({
        comparisonName: echoData.comparisonName,
        tenantCode: echoData.tenantCode,
        remark: echoData.remark,
      });

      const list = echoData.ratios.map((item, index) => {
        return {
          key: index,
          ...item,
        };
      });
      list[list.length - 1].key = 'default';
      list.forEach((item) => {
        compatableModalForm.setFieldValue(`rangeMin${item.key}`, item.rangeMin);
        compatableModalForm.setFieldValue(`rangeMax${item.key}`, item.rangeMax);
      });
      setCoefficientData(list);
    }

    if (Object.keys(echoData).length !== 0 && titleType === 'COPY') {
      compatableModalForm.setFieldsValue({
        comparisonName: '',
      });
    }
  }, [echoData]);

  useEffect(() => {
    // 在新增时默认选中业务线的第一个选项
    if (titleType === 'ADD' && tenantCodeOptions.length > 0) {
      const currentTenantCode = compatableModalForm.getFieldValue('tenantCode');
      if (!currentTenantCode) {
        compatableModalForm.setFieldsValue({
          tenantCode: tenantCodeOptions[0].value,
        });
      }
    }
  }, [tenantCodeOptions, titleType, compatableModalForm]);

  const handleClickAddRow = useCallback(() => {
    const list = JSON.parse(JSON.stringify(coefficientData));
    const Key = (Math.random() + new Date().getTime()).toString(32).slice(0, 8);

    // 更新文案
    const key1Item = list.find((v) => v.key === 'default');
    if (list.length > 0) {
      key1Item.isAll = '其他';
    }

    const item = {
      key: Key,
      ratioReorder: '', // 排序使用
      isAll: '',
      rangeMin: 1,
      rangeMax: '',
      details: [],
    };

    compatableModalForm.setFieldValue(`rangeMin${Key}`, 1);

    const filterList = list.filter((v) => v.key !== 'default');
    filterList.push(item);
    filterList.push(key1Item);

    const curIndex = filterList.findIndex((val) => val.key === Key);

    // 判断上一行最大值是否存在 则 根据最大值+1
    if (filterList[curIndex - 1]?.rangeMax) {
      filterList[curIndex].rangeMin = +filterList[curIndex - 1]?.rangeMax + 1;
      compatableModalForm.setFieldValue(
        `rangeMin${filterList[curIndex].key}`,
        +filterList[curIndex - 1]?.rangeMax + 1,
      );
      // 判断上一行最小值是否存在 则 根据最小值+1
    } else if (filterList[curIndex - 1]?.rangeMin) {
      filterList[curIndex].rangeMin = +filterList[curIndex - 1]?.rangeMin + 1;
      compatableModalForm.setFieldValue(
        `rangeMin${filterList[curIndex].key}`,
        +filterList[curIndex - 1]?.rangeMin + 1,
      );
    }

    const mapList = filterList.map((itemVal, index) => {
      return {
        ...itemVal,
        isAll: itemVal.isAll === '全部' ? 'ALL' : 'OTHER',
        ratioReorder: index + 1,
      };
    });

    setCoefficientData(mapList);
  }, [coefficientData]);

  const handleClickDel = useCallback(
    (key) => {
      const list = JSON.parse(JSON.stringify(coefficientData));
      const newlist = list.filter((item) => item.key !== key);
      if (newlist.length === 1) {
        const key1Item = list.find((v) => v.key === 'default');
        key1Item.isAll = '全部';
      }

      const mapList = newlist.map((item, index) => {
        return {
          ...item,
          isAll: item.isAll === '全部' ? 'ALL' : 'OTHER',
          ratioReorder: index + 1,
        };
      });
      setCoefficientData(mapList);
    },
    [coefficientData],
  );

  const modalTitle = useCallback(() => {
    switch (titleType) {
      case 'ADD':
        return '新增';
      case 'EDIT':
        return '编辑';
      case 'COPY':
        return '复制';
      case 'LOOK':
        return '查看';
    }
  }, [titleType]);

  const footerBtn = useCallback(() => {
    if (titleType === 'LOOK') {
      return [
        <Button key="back" onClick={handleClickCancel}>
          返回
        </Button>,
      ];
    } else {
      return [
        <Button key="back" onClick={handleClickCancel}>
          取消
        </Button>,
        <Button
          key="submit"
          type="primary"
          onClick={async () => {
            try {
              const values = await compatableModalForm.validateFields();
              if (values) {
                handleClickOk(
                  { ...values, tenantCodeOptions },
                  coefficientData,
                );
              }
            } catch (error) {
              console.log('error', error);
            }
          }}
        >
          提交
        </Button>,
      ];
    }
  }, [titleType, coefficientData, compatableModalForm, tenantCodeOptions]);

  const titleInput = useMemo(() => {
    if (compatableModalForm.getFieldValue('comparisonName')) {
      return compatableModalForm.getFieldValue('comparisonName');
    } else if (echoData?.comparisonName && titleType !== 'COPY') {
      return echoData.comparisonName;
    } else {
      return '请输入';
    }
  }, [inputTooltip, echoData.comparisonName, compatableModalForm, titleType]);

  const handleComparisonNameChange = useCallback(
    (value) => {
      setInputTooltip(value.target.value);
    },
    [inputTooltip],
  );

  return (
    <Modal
      width={1100}
      maskClosable={false}
      open={compatableModalVisible}
      title={modalTitle()}
      onCancel={handleClickCancel}
      footer={footerBtn()}
    >
      <Form
        form={compatableModalForm}
        labelCol={{ span: 3 }}
        wrapperCol={{ span: 22 }}
      >
        <Tooltip
          placement="topLeft"
          overlayClassName="comparisonNameTooltip"
          trigger={['focus']}
          title={titleInput}
        >
          <Form.Item
            label="系数名称"
            name="comparisonName"
            rules={[
              {
                required: true,
                message: '请输入',
              },
            ]}
          >
            <Input
              showCount
              maxLength={100}
              style={{ width: 180 }}
              placeholder="请输入"
              onChange={handleComparisonNameChange}
              disabled={titleType === 'LOOK'}
            />
          </Form.Item>
        </Tooltip>
        <Form.Item
          label="业务线"
          name="tenantCode"
          rules={[
            {
              required: true,
              message: '请选择',
            },
          ]}
        >
          <Select
            placeholder="请选择"
            style={{ width: 180 }}
            options={tenantCodeOptions}
            disabled={
              titleType === 'LOOK' ||
              titleType === 'EDIT' ||
              titleType === 'COPY'
            }
          />
        </Form.Item>

        <Form.Item label="备注" name="remark">
          <TextArea
            style={{ width: 500, height: 100 }}
            placeholder="请输入"
            maxLength={500}
            showCount
            disabled={titleType === 'LOOK'}
          />
        </Form.Item>
        <Form.Item label="系数详情">
          <Button
            type="primary"
            onClick={handleClickAddRow}
            disabled={titleType === 'LOOK'}
          >
            添加
          </Button>
        </Form.Item>
        <CoefficientTable
          titleType={titleType}
          compatableModalForm={compatableModalForm}
          coefficientData={coefficientData}
          handleClickDel={handleClickDel}
          setCoefficientData={setCoefficientData}
        />
      </Form>
    </Modal>
  );
};
export default CompatableModal;
