import {
  Button,
  Col,
  Form,
  Input,
  message,
  Modal,
  Row,
  Select,
  Space,
  Table,
  Tooltip,
} from 'antd';
import BigNumber from 'bignumber.js';
import React, { useCallback, useEffect, useMemo, useState } from 'react';

const { Option } = Select;

// 最多14个:
const RATIO =
  /^\d+(\.\d{1,2})?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?(:\d+(\.\d{1,2})?)?$/;
const NUM = /^\d+(\.\d{1,6})?$/;

const formItemLayout = {
  labelCol: { span: 6 },
  wrapperCol: { span: 8 },
};

const formTailLayout = {
  labelCol: { span: 6 },
  wrapperCol: { span: 8, offset: 2 },
};

const ChildModal = (props) => {
  const {
    isDisabled,
    applyScope,
    childVisible,
    handleChildModalOk,
    handleChildModalCancel,
  } = props;

  const [childModalForm] = Form.useForm();
  const [childModalFormTable] = Form.useForm();

  const [inputTooltip, setInputTooltip] = useState('');
  const [selectValue, setSelectValue] = useState('MANU');
  const [dataSource, setDataSource] = useState([]);
  const [manudata, setManuData] = useState([]);

  const columns = useMemo(() => {
    return selectValue === 'MANU'
      ? [
          {
            title: (
              <div>
                <span style={{ color: '#FF4D50' }}>*</span> 定义域
              </div>
            ),
            dataIndex: 'name',
            key: 'name',
            align: 'center',
            width: 500,
            render: (_, record) => {
              return (
                <Space>
                  <Form.Item
                    name={`definitionMin${record.key}`}
                    rules={[
                      ({ getFieldValue }) => ({
                        validator(rule, value) {
                          let lastRowKey = '';
                          const list = JSON.parse(JSON.stringify(manudata));
                          const curIndex = list.findIndex(
                            (item) => item.key === record.key,
                          );
                          if (list[curIndex - 1]) {
                            lastRowKey = list[curIndex - 1].key;
                          }

                          if (!value && value !== 0) {
                            return Promise.reject(new Error('请输入'));
                          } else if (!NUM.test(value)) {
                            return Promise.reject(
                              new Error('请输入数字，最多支持小数点后6位'),
                            );
                          } else if (
                            lastRowKey &&
                            Number(value) <
                              getFieldValue(`definitionMax${lastRowKey}`)
                          ) {
                            return Promise.reject(
                              new Error('当前最小值必须大于上一行最大值'),
                            );
                          }
                          return Promise.resolve();
                        },
                      }),
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      style={{ width: 130 }}
                      disabled={isDisabled}
                      allowClear
                      value={record.definitionMin}
                      onChange={(e) => {
                        handleChangeDefinationMin(e, record.key);
                      }}
                    />
                  </Form.Item>
                  <span
                    style={{
                      marginLeft: 5,
                      marginRight: 5,
                    }}
                  >
                    ——
                  </span>
                  <Form.Item
                    name={`definitionMax${record.key}`}
                    rules={[
                      ({ getFieldValue }) => ({
                        validator(rule, value) {
                          let lastRowKey = '';
                          const list = JSON.parse(JSON.stringify(manudata));
                          const curIndex = list.findIndex(
                            (item) => item.key === record.key,
                          );

                          if (list[curIndex - 1]) {
                            lastRowKey = list[curIndex - 1].key;
                          }
                          if (!value && value !== 0) {
                            return Promise.reject(new Error('请输入'));
                          } else if (!NUM.test(value)) {
                            return Promise.reject(
                              new Error('请输入数字，最多支持小数点后6位'),
                            );
                          } else if (
                            Number(value) <
                            getFieldValue(`definitionMin${record.key}`)
                          ) {
                            return Promise.reject(
                              new Error('最大值不能小于最小值'),
                            );
                          } else if (
                            lastRowKey &&
                            Number(
                              getFieldValue(`definitionMin${record.key}`),
                            ) ===
                              Number(
                                getFieldValue(`definitionMax${lastRowKey}`),
                              ) &&
                            Number(
                              getFieldValue(`definitionMax${record.key}`),
                            ) ===
                              Number(
                                getFieldValue(`definitionMin${record.key}`),
                              )
                          ) {
                            return Promise.reject(
                              new Error('定义域存在重叠范围，请修改'),
                            );
                          }
                          return Promise.resolve();
                        },
                      }),
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      style={{ width: 130 }}
                      disabled={isDisabled}
                      allowClear
                      value={record.definitionMax}
                      onChange={(e) => {
                        handleChangeDefinationMax(e, record.key);
                      }}
                    />
                  </Form.Item>
                </Space>
              );
            },
          },
          {
            title: (
              <div>
                <span style={{ color: '#FF4D50' }}>*</span> 值域
              </div>
            ),
            dataIndex: 'age',
            key: 'age',
            align: 'center',
            width: 500,
            render: (_, record) => {
              return (
                <Space>
                  <Form.Item
                    name={`valueMin${record.key}`}
                    rules={[
                      { required: true, message: '请输入' },
                      {
                        pattern: NUM,
                        message: '请输入数字，最多支持小数点后6位',
                      },
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      disabled={isDisabled}
                      allowClear
                      style={{ width: 130 }}
                      onChange={(e) => {
                        handleChangeValueMin(e, record.key);
                      }}
                    />
                  </Form.Item>
                  <span style={{ marginLeft: 5, marginRight: 5 }}>——</span>
                  <Form.Item
                    name={`valueMax${record.key}`}
                    rules={[
                      { required: true, message: '请输入' },
                      {
                        pattern: NUM,
                        message: '请输入数字，最多支持小数点后6位',
                      },
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      disabled={isDisabled}
                      allowClear
                      style={{ width: 130 }}
                      onChange={(e) => {
                        handleChangeValueMax(e, record.key);
                      }}
                    />
                  </Form.Item>
                </Space>
              );
            },
          },
          {
            title: '操作',
            dataIndex: 'age',
            key: 'age',
            align: 'center',
            width: 200,
            render: (_, record) => (
              <Button
                disabled={isDisabled}
                type="link"
                onClick={() => {
                  handleClickDel(record.key);
                }}
              >
                删除
              </Button>
            ),
          },
        ]
      : [
          {
            title: '定义域',
            dataIndex: 'name',
            key: 'name',
            align: 'center',
            width: 500,
            render: (_, record) => {
              return (
                <>
                  <Space>{`( ${
                    record.definitionMin === 0 ? 0 : `${record.definitionMin}*n`
                  } , ${
                    record.definitionMax === 1
                      ? 'n'
                      : `${record.definitionMax}*n`
                  } ]`}</Space>
                </>
              );
            },
          },
          {
            title: (
              <div>
                <span style={{ color: '#FF4D50' }}>*</span> 值域
              </div>
            ),
            dataIndex: 'age',
            key: 'age',
            align: 'center',
            width: 500,
            render: (_, record) => {
              return (
                <Space>
                  <Form.Item
                    name={`valueMin${record.key}`}
                    rules={[
                      { required: true, message: '请输入' },
                      {
                        pattern: NUM,
                        message: '请输入数字，最多支持小数点后6位',
                      },
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      disabled={isDisabled}
                      allowClear
                      style={{ width: 130 }}
                      onChange={(e) => {
                        handleChangeValueMin(e, record.key);
                      }}
                    />
                  </Form.Item>
                  <span style={{ marginLeft: 5, marginRight: 5 }}>——</span>
                  <Form.Item
                    name={`valueMax${record.key}`}
                    rules={[
                      { required: true, message: '请输入' },
                      {
                        pattern: NUM,
                        message: '请输入数字，最多支持小数点后6位',
                      },
                    ]}
                    style={{ marginRight: 0, marginBottom: 0 }}
                  >
                    <Input
                      disabled={isDisabled}
                      allowClear
                      style={{ width: 130 }}
                      onChange={(e) => {
                        handleChangeValueMax(e, record.key);
                      }}
                    />
                  </Form.Item>
                </Space>
              );
            },
          },
        ];
  }, [dataSource, selectValue, manudata]);

  useEffect(() => {
    let value = '';
    if (applyScope?.rangeMin && applyScope?.rangeMax) {
      value = `${applyScope?.rangeMin} —— ${applyScope?.rangeMax}`;
    } else if (applyScope.isAll === 'ALL') {
      value = '全部';
    } else if (applyScope.isAll === 'OTHER') {
      value = '其他';
    }

    childModalForm.setFieldsValue({
      range: value,
    });

    // 回显
    if (applyScope?.details && applyScope?.details?.length !== 0) {
      childModalForm.setFieldsValue({
        inputType: applyScope?.details[0].inputType,
        percentage: applyScope?.details[0].percentage,
      });
      setSelectValue(applyScope?.details[0].inputType);

      const list = applyScope?.details.map((item, index) => {
        return {
          key: index + 1,
          ...item,
        };
      });

      if (applyScope?.details[0].inputType === 'MANU') {
        setManuData(list);
      } else {
        setDataSource(list);
      }

      list.forEach((item) => {
        if (applyScope?.details[0].inputType === 'MANU') {
          childModalFormTable.setFieldValue(
            `definitionMin${item.key}`,
            item.definitionMin,
          );
          childModalFormTable.setFieldValue(
            `definitionMax${item.key}`,
            item.definitionMax,
          );
        }
        childModalFormTable.setFieldValue(`valueMin${item.key}`, item.valueMin);
        childModalFormTable.setFieldValue(`valueMax${item.key}`, item.valueMax);
      });
    }
  }, [childVisible]);

  const handleSelectChange = useCallback(
    (value) => {
      setSelectValue(value);
      setDataSource([]);
      setManuData([]);
      if (value === 'PROPORTION' && manudata.length !== 0) {
        message.warning('切换录入类型后原始数据清除！');
        childModalFormTable.resetFields();
      } else if (value === 'MANU' && dataSource.length !== 0) {
        message.warning('切换录入类型后原始数据清除！');
        childModalForm.setFieldsValue({
          percentage: '',
        });
      }
    },
    [childModalFormTable, dataSource, manudata],
  );

  const handleClickAdd = useCallback(() => {
    const list = JSON.parse(JSON.stringify(manudata));
    const Key = (Math.random() + new Date().getTime()).toString(32).slice(0, 8);

    const item = {
      key: Key,
      inputType: 'MANU',
      definitionMin: '',
      definitionMax: '',
      valueMin: '',
      valueMax: '',
      detailReorder: '',
    };
    list.push(item);
    const maplist = list.map((itemVal, index) => {
      return {
        ...itemVal,
        detailReorder: index + 1,
      };
    });
    setManuData(maplist);
  }, [manudata]);

  const handleClickDel = useCallback(
    (key) => {
      const list = JSON.parse(JSON.stringify(manudata));
      const fList = list.filter((item) => item.key !== key);
      const maplist = fList.map((item, index) => {
        return {
          ...item,
          detailReorder: index + 1,
        };
      });
      setManuData(maplist);
    },
    [manudata],
  );

  const handleChangeDefinationMin = useCallback(
    (e, key) => {
      const list = JSON.parse(JSON.stringify(manudata));
      const curItem = list.find((item) => item.key === key);
      curItem.definitionMin = e.target.value;
      setManuData(list);
    },
    [manudata],
  );

  const handleChangeDefinationMax = useCallback(
    (e, key) => {
      const list = JSON.parse(JSON.stringify(manudata));
      const curItem = list.find((item) => item.key === key);
      curItem.definitionMax = e.target.value;
      setManuData(list);
    },
    [manudata],
  );

  const handleChangeValueMin = useCallback(
    (e, key) => {
      const list = JSON.parse(JSON.stringify(dataSource));
      const list1 = JSON.parse(JSON.stringify(manudata));

      if (selectValue === 'MANU') {
        const curItem = list1.find((item) => item.key === key);
        curItem.valueMin = e.target.value;
        setManuData(list1);
      } else {
        const curItem = list.find((item) => item.key === key);
        curItem.valueMin = e.target.value;
        setDataSource(list);
      }
    },
    [dataSource, manudata, selectValue],
  );

  const handleChangeValueMax = useCallback(
    (e, key) => {
      const list = JSON.parse(JSON.stringify(dataSource));
      const list1 = JSON.parse(JSON.stringify(manudata));

      if (selectValue === 'MANU') {
        const curItem = list1.find((item) => item.key === key);
        curItem.valueMax = e.target.value;
        setManuData(list1);
      } else {
        const curItem = list.find((item) => item.key === key);
        curItem.valueMax = e.target.value;
        setDataSource(list);
      }
    },
    [dataSource, manudata, selectValue],
  );

  const handleChangePercentageValidator = useCallback((_, value) => {
    if (!RATIO.test(value)) {
      return Promise.reject(
        new Error('请输入数字，支持小数点后2位，且不超过15个比例值'),
      );
    } else if (value.split(':').length) {
      const arr = value.split(':');
      const sum = arr.reduce((pre, cur) => {
        const x = new BigNumber(pre);
        const y = new BigNumber(cur);
        return x.plus(y);
      }, 0);
      if (Number(sum) === 1) {
        return Promise.resolve();
      } else {
        return Promise.reject(new Error('百分比和不为 1'));
      }
    }
    return Promise.resolve();
  }, []);

  const handleClickTrial = useCallback(async () => {
    try {
      const values = await childModalForm.validateFields();
      if (values) {
        childModalFormTable.resetFields();
        const { inputType, percentage } = childModalForm.getFieldsValue();
        const arr = percentage.split(':');
        const list = [];

        const definitionMaxSun = (index) => {
          let x = new BigNumber(0);
          arr.forEach((v, i) => {
            if (i < index) {
              const y = new BigNumber(v);
              x = x.plus(y);
            }
          });
          return Number(x);
        };

        for (let index = 0; index < arr.length; index++) {
          if (index === 0) {
            list.push({
              key: index,
              detailReorder: index + 1,
              inputType,
              percentage,
              definitionMin: 0,
              definitionMax: +arr[index],
              valueMin: '',
              valueMax: '',
            });
          } else if (index + 1 === arr.length) {
            list.push({
              key: index,
              detailReorder: index + 1,
              inputType,
              percentage,
              definitionMin: +list[index - 1].definitionMax,
              definitionMax: 1,
              valueMin: '',
              valueMax: '',
            });
          } else {
            list.push({
              key: index,
              detailReorder: index + 1,
              inputType,
              percentage,
              definitionMin: list[index - 1].definitionMax,
              definitionMax: definitionMaxSun(index + 1),
              valueMin: '',
              valueMax: '',
            });
          }
        }
        setDataSource(list);
      }
    } catch (error) {
      console.log('error:..', error);
    }
  }, [childModalForm]);

  const handleChildModalSubmit = useCallback(async () => {
    try {
      const values = await Promise.all([
        childModalForm.validateFields(),
        childModalFormTable.validateFields(),
      ]);
      if (values) {
        handleChildModalOk(
          selectValue === 'MANU' ? manudata : dataSource,
          applyScope,
        );
      }
    } catch (error) {
      console.log('error', error);
    }
  }, [dataSource, manudata, selectValue, childModalFormTable, childModalForm]);

  const footerBtn = useCallback(() => {
    if (isDisabled) {
      return [
        <Button key="back" onClick={handleChildModalCancel}>
          返回
        </Button>,
      ];
    } else {
      return [
        <Button key="back" onClick={handleChildModalCancel}>
          取消
        </Button>,
        <Button key="submit" type="primary" onClick={handleChildModalSubmit}>
          提交
        </Button>,
      ];
    }
  }, [
    isDisabled,
    dataSource,
    manudata,
    selectValue,
    childModalFormTable,
    childModalForm,
  ]);

  const titleInput = useMemo(() => {
    if (childModalForm.getFieldValue('percentage')) {
      return childModalForm.getFieldValue('percentage');
    } else if (applyScope.details && applyScope?.details[0]?.percentage) {
      return applyScope?.details[0]?.percentage;
    } else {
      return '请输入';
    }
  }, [inputTooltip, applyScope]);

  const handlePercentageChange = useCallback(
    (value) => {
      setInputTooltip(value.target.value);
    },
    [inputTooltip],
  );

  return (
    <Modal
      width={900}
      title={isDisabled ? '查看' : '编辑'}
      maskClosable={false}
      open={childVisible}
      onCancel={handleChildModalCancel}
      footer={footerBtn()}
    >
      <Form form={childModalForm} {...formItemLayout} layout="inline">
        <Row gutter={24}>
          <Col span={12}>
            <Form.Item style={{ width: 404 }} label="适用范围" name="range">
              <Input style={{ width: 200 }} placeholder="请输入" disabled />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              style={{ marginBottom: 20 }}
              label="录入类型"
              name="inputType"
              initialValue="MANU"
            >
              <Select
                style={{ width: 200 }}
                value={selectValue}
                getPopupContainer={(triggerNode) => triggerNode.parentElement}
                onChange={handleSelectChange}
                disabled={isDisabled}
              >
                <Option value="MANU">手工录入</Option>
                <Option value="PROPORTION">比例录入</Option>
              </Select>
            </Form.Item>
          </Col>
          {selectValue === 'PROPORTION' ? (
            <>
              <Col span={12}>
                <Tooltip
                  placement="topLeft"
                  overlayClassName="percentageTooltip"
                  trigger={['focus']}
                  title={titleInput}
                >
                  <Form.Item
                    className="formItemErr"
                    label="百分比"
                    name="percentage"
                    rules={[
                      { required: true, message: '请输入百分比' },
                      {
                        validator: handleChangePercentageValidator,
                      },
                    ]}
                  >
                    <Input
                      style={{ width: 200 }}
                      placeholder="请输入"
                      onChange={handlePercentageChange}
                      disabled={isDisabled}
                    />
                  </Form.Item>
                </Tooltip>
              </Col>
              <Col span={12}>
                <Form.Item label="" name="input">
                  <Button
                    disabled={isDisabled}
                    type="primary"
                    onClick={handleClickTrial}
                  >
                    试算
                  </Button>
                </Form.Item>
              </Col>
            </>
          ) : (
            <Col span={12}>
              <Form.Item {...formTailLayout} label="" name="input">
                <Button
                  disabled={isDisabled}
                  type="primary"
                  onClick={handleClickAdd}
                >
                  添加
                </Button>
              </Form.Item>
            </Col>
          )}
        </Row>
      </Form>
      <Form form={childModalFormTable}>
        {selectValue !== 'MANU' ? (
          <div style={{ marginLeft: 20, marginTop: 20 }}>
            注：请使用&ldquo;:&rdquo;进行比例分割，如：0.5:0.5。可用n表示范围最大值。
          </div>
        ) : null}
        <Table
          pagination={false}
          bordered
          style={{ marginTop: '20px', marginLeft: '20px' }}
          columns={columns}
          dataSource={selectValue === 'MANU' ? manudata : dataSource}
        />
      </Form>
    </Modal>
  );
};

export default ChildModal;
