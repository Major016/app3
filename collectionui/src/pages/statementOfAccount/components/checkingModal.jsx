import 'dayjs/locale/zh-cn';

import {
  Button,
  Col,
  DatePicker,
  Form,
  Input,
  message,
  Modal,
  Radio,
  Row,
  Select,
  Table,
  Tag,
} from 'antd';
import locale from 'antd/es/date-picker/locale/zh_CN';
import { useCallback, useEffect, useMemo, useState } from 'react';

import FragmentUpload from '@/components/fragmentUpload';
import { NUM_PRICE_PRICE } from '@/pages/billingDetails/constant';
import { dayjsFormat, dayjsMonthFormat } from '@/utils/dayJs';
import { fileDownload } from '@/utils/fileDownload';

import { attachmentDownload } from '../service';

const { TextArea } = Input;

const { RangePicker } = DatePicker;

const CheckingModal = (props) => {
  const {
    isModalOpen,
    isDetailModal,
    setIsModalOpen,
    detailModalData,
    handleReconciliation,
    handleModalClickAmend,
  } = props;

  const [form] = Form.useForm();

  const [loading, setLoading] = useState(false);

  const uploadItemLayout = useMemo(() => {
    return {
      labelCol: { span: 8, flex: '135px' },
      wrapperCol: { span: 24 },
    };
  }, []);

  const formItemLayout = useMemo(() => {
    return {
      labelCol: {
        xs: { span: 24 },
        sm: { span: 7 },
      },
      wrapperCol: {
        xs: { span: 24 },
        sm: { span: 17 },
      },
    };
  }, []);

  const columns = useMemo(() => {
    return [
      {
        title: 'BPM工单号',
        dataIndex: 'bpmCode',
        key: 'bpmCode',
        render: (bpmCode, record) => (
          <Button
            type="link"
            onClick={() => {
              window.open(record.url);
            }}
          >
            {bpmCode}
          </Button>
        ),
      },
      {
        title: '提交时间',
        dataIndex: 'commitTime',
        key: 'commitTime',
      },
      {
        title: '审批状态',
        dataIndex: 'status',
        key: 'status',
      },
      {
        title: '审批备注',
        dataIndex: 'remark',
        key: 'remark',
      },
    ];
  }, []);

  useEffect(() => {
    const fileList = detailModalData?.attachmentsInfoList?.map(
      (item, index) => {
        return {
          ...item,
          uid: index,
          name: item.fileName,
          url: item.ossUrl,
          status: 'done',
          response: {
            data: {
              ...item,
            },
          },
        };
      },
    );

    form.setFieldsValue({
      statementAccountCode: detailModalData?.statementAccountCode,
      batchNo: dayjsMonthFormat(
        `${detailModalData?.batchNo?.slice(
          0,
          4,
        )}-${detailModalData?.batchNo?.slice(4)}`,
      ),
      feeName: detailModalData?.feeName,
      feeCode: detailModalData?.feeCode,
      supplierTypeName: detailModalData?.supplierTypeName,
      supplierShortName: detailModalData?.supplierShortName,
      supplierCode: detailModalData?.supplierCode,
      statementAmount: detailModalData?.statementAmount,
      period: [
        dayjsFormat(detailModalData?.cycleBeginTime),
        dayjsFormat(detailModalData?.cycleEndTime),
      ],
      supplierStatementAmount: detailModalData?.supplierStatementAmount,
      statementStandard: detailModalData?.statementStandard,
      remark: detailModalData?.remark,
      differenceRate: [detailModalData?.differenceRate],
      fileList,
    });
  }, [detailModalData]);

  const handleClickDownloadFile = useCallback(async (ossUrl) => {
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
  }, []);

  const handleloading = useCallback((value) => {
    setLoading(value);
  }, []);

  const handleModalAmend = useCallback(() => {
    handleModalClickAmend(detailModalData);
  }, [detailModalData]);

  const handleModalOk = useCallback(async () => {
    try {
      const values = await form.validateFields();
      if (values) {
        handleReconciliation(values);
      }
    } catch (error) {
      console.log(error);
    }
  }, [form]);

  const modalFooter = useMemo(() => {
    return isDetailModal
      ? [
          <Button
            key="back"
            onClick={() => {
              setIsModalOpen(false);
            }}
          >
            取消
          </Button>,
          detailModalData?.bpmInfos?.length > 0 &&
            detailModalData?.bpmInfos[0]?.status === '审批不通过' && (
              <Button key="submit" type="primary" onClick={handleModalAmend}>
                修改
              </Button>
            ),
        ]
      : [
          <Button
            loading={loading}
            key="back"
            onClick={() => {
              setIsModalOpen(false);
            }}
          >
            取消
          </Button>,
          <Button
            loading={loading}
            key="submit"
            type="primary"
            onClick={handleModalOk}
          >
            提交审批
          </Button>,
        ];
  }, [loading, detailModalData]);

  return (
    <Modal
      width={990}
      open={isModalOpen}
      title={isDetailModal ? '对账详情' : '对账'}
      footer={modalFooter}
    >
      <Form
        {...formItemLayout}
        disabled={isDetailModal}
        form={form}
        name="control-hooks"
      >
        <Row gutter={24}>
          <Col span={12}>
            <Form.Item name="statementAccountCode" label="对账单编号">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="batchNo"
              label="对账单批次"
              rules={[{ required: true, message: '请选择' }]}
            >
              <DatePicker
                disabled
                picker="month"
                style={{ width: '100%' }}
                locale={locale}
              />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="feeName" label="费用类型">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="feeCode" label="费用类型编号">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="supplierShortName" label="供应商简称">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="supplierTypeName" label="供应商类型">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="supplierCode" label="供应商编码">
              <Input disabled allowClear placeholder="请输入" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="period" label="对账周期">
              <RangePicker disabled style={{ width: '100%' }} locale={locale} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="statementAmount" label="对账单金额">
              <Input disabled allowClear placeholder="请输入" suffix="元" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="supplierStatementAmount"
              label="供应商对账单金额"
              rules={[
                { required: true, message: '请输入' },
                {
                  validator: (rule, value) => {
                    if (value && !NUM_PRICE_PRICE.test(value)) {
                      return Promise.reject(
                        new Error('请输入数字，支持小数点后2位'),
                      );
                    } else if (value && Number(value) <= 0) {
                      return Promise.reject(new Error('请输入大于0的数值'));
                    }
                    return Promise.resolve();
                  },
                },
              ]}
            >
              <Input allowClear placeholder="请输入" suffix="元" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="statementStandard"
              label="结算金额以谁为准"
              rules={[{ required: true, message: '请选择' }]}
            >
              <Radio.Group>
                <Radio value={1}>以甲方为准</Radio>
                <Radio value={2}>以供应商为准</Radio>
              </Radio.Group>
            </Form.Item>
          </Col>
          <Col span={12}>
            {isDetailModal ? (
              <Form.Item name="differenceRate" label="差异率">
                <Select
                  mode="multiple"
                  tagRender={(data) => {
                    return (
                      <Tag
                        color={detailModalData?.highLight ? 'red' : null}
                        style={{ marginInlineEnd: 4 }}
                      >
                        {data.value}
                      </Tag>
                    );
                  }}
                />
              </Form.Item>
            ) : null}
          </Col>
          <Col span={24}>
            {isDetailModal ? (
              <Form.Item {...uploadItemLayout} label="供应商对账文件">
                {detailModalData?.attachmentsInfos?.map((item, index) => {
                  return (
                    <>
                      <Button
                        disabled={false}
                        onClick={() => {
                          handleClickDownloadFile(item.ossUrl);
                        }}
                        key={index}
                        type="link"
                      >
                        {item.fileName}
                      </Button>
                      <br />
                    </>
                  );
                })}
              </Form.Item>
            ) : (
              <Form.Item
                {...uploadItemLayout}
                name="fileList"
                valuePropName="fileList"
                extra="支持上传格式.zip、.xlsx、.xls、.csv、.pdf，单个文件大小不超过200M"
                label="供应商对账文件"
                rules={[
                  { required: true, message: '请上传文件' },
                  () => ({
                    validator(rule, value) {
                      if (value?.status !== 'error') {
                        return Promise.resolve();
                      }
                      return Promise.reject(new Error('文件上传失败'));
                    },
                  }),
                ]}
                getValueFromEvent={(e) => {
                  if (Array.isArray(e)) {
                    return e;
                  }
                  return e?.fileList;
                }}
              >
                <FragmentUpload
                  value={detailModalData?.attachmentsInfoList?.map(
                    (item, index) => {
                      return {
                        ...item,
                        uid: index,
                        name: item.fileName,
                        url: item.ossUrl,
                        status: 'done',
                        response: {
                          data: {
                            ...item,
                          },
                        },
                      };
                    },
                  )}
                  uploadType={2}
                  acceptType={['.zip', '.xlsx', '.csv', '.xls', '.pdf']}
                  handleloading={handleloading}
                />
              </Form.Item>
            )}
          </Col>
          <Col span={24}>
            <Form.Item {...uploadItemLayout} name="remark" label="备注">
              <TextArea
                rows={4}
                showCount
                maxLength={500}
                allowClear
                placeholder="请输入"
              />
            </Form.Item>
          </Col>
        </Row>
      </Form>
      {isDetailModal && (
        <Table
          rowKey="status"
          columns={columns}
          dataSource={detailModalData?.bpmInfos}
          pagination={false}
          scroll={{ y: 300 }}
          size="small"
        />
      )}
    </Modal>
  );
};

export default CheckingModal;
