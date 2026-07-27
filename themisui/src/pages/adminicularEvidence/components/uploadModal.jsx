import { Button, Col, Form, Input, Modal, Row, Select, Spin } from 'antd';
import { message } from 'antd/lib';
import { useCallback, useEffect, useState } from 'react';

import FragmentUpload from '@/components/fragmentUpload';
import { HTTP_CODE } from '@/constant/httpCode';
import { transferSubjectList } from '@/services/adminicularEvidence';
import { fileDownload } from '@/utils/fileDownload';

import { typeOptions } from '../constant';
import {
  evidenceNatchAdd,
  evidenceNatchList,
  localDownloadFile,
} from '../service';

const { TextArea } = Input;

const formItemLayout = {
  labelCol: {
    xs: { span: 12 },
    sm: { span: 7 },
  },
  wrapperCol: {
    xs: { span: 12 },
    sm: { span: 17 },
  },
};

const ItemLayout = {
  labelCol: { span: 8, flex: '93px' },
  wrapperCol: { span: 24 },
};

const UploadModal = (props) => {
  const { isModalOpen, handleModalCancel, handleModalOk } = props;

  const [foption, setFoption] = useState([]);
  const [fetching, setFetching] = useState(false);
  const [loading, setLoading] = useState(false);
  const [transferSubjectOptions, setTransferSubjectOptions] = useState([]);

  const [form] = Form.useForm();

  useEffect(() => {
    getOptions();
  }, []);

  const getOptions = async () => {
    try {
      const res = await transferSubjectList({});
      if (res.code === HTTP_CODE.SUCCESS) {
        setTransferSubjectOptions(res.data);
      }
    } catch (error) {
      console.log(error);
    }
  };

  const handleloading = (value) => {
    setLoading(value);
  };

  const handleClickDownload = useCallback(async () => {
    const value = form.getFieldValue('fileIdEn');
    try {
      const res = await localDownloadFile({
        fileIdEn: value.response.data,
      });
      fileDownload(res);
    } catch (error) {
      message.error('下载失败！');
    }
  }, []);

  const handleOk = useCallback(async () => {
    try {
      const values = await form.validateFields();
      if (values) {
        const { fileIdEn } = values;

        const res = await evidenceNatchAdd({
          ...values,
          fileIdEn: fileIdEn.response.data,
        });
        if (res.code === HTTP_CODE.SUCCESS) {
          message.success('操作成功');
          handleModalOk();
        } else {
          message.error(res);
        }
      }
    } catch (error) {
      console.log('error', error);
    }
  }, []);

  const handleInputChange = useCallback(
    async (value) => {
      if (value) {
        const obj = foption.find((item) => item.batchNo === value);
        form.setFieldsValue({
          companyShortName: obj.companyShortName,
          transferSubject: obj.transferSubject,
        });
      } else {
        form.setFieldsValue({
          companyShortName: '',
          transferSubject: '',
        });
      }
    },
    [foption],
  );

  const handleSearch = useCallback((value) => {
    searchFile(value);
  }, []);

  let timeout = null;

  const searchFile = useCallback(
    (value) => {
      if (timeout) {
        clearTimeout(timeout);
        timeout = null;
      }

      const fake = async () => {
        setFetching(true);
        setFoption([]);
        try {
          const res = await evidenceNatchList({ batchNo: value });
          if (res?.code === HTTP_CODE.SUCCESS) {
            setFetching(false);
            const options = res?.data?.map((item) => {
              return {
                ...item,
                label: item.batchNo,
                value: item.batchNo,
              };
            });
            setFoption(options);
          }
        } catch (error) {
          setFetching(false);
        }
      };

      if (value) {
        timeout = setTimeout(fake, 300);
      } else {
        setFetching(false);
      }
    },
    [foption, timeout],
  );

  return (
    <>
      <Modal
        width={700}
        title="上传证据"
        okText="确认"
        cancelText="取消"
        open={isModalOpen}
        maskClosable={false}
        footer={[
          <Button key="back" loading={loading} onClick={handleModalCancel}>
            取消
          </Button>,
          <Button
            key="submit"
            loading={loading}
            type="primary"
            onClick={handleOk}
          >
            确认
          </Button>,
        ]}
      >
        <Form form={form} {...formItemLayout}>
          <Row gutter={24}>
            <Col span={12}>
              <Form.Item
                name="batchNo"
                label="批次号"
                rules={[{ required: true, message: '请输入' }]}
              >
                <Select
                  allowClear
                  showSearch
                  filterOption={false}
                  placeholder="请输入"
                  onSearch={handleSearch}
                  onChange={handleInputChange}
                  options={foption}
                  notFoundContent={fetching ? <Spin size="small" /> : null}
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="companyShortName"
                label="公司简称"
                rules={[{ required: true, message: '请输入' }]}
              >
                <Input allowClear disabled placeholder="请输入" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="transferSubject"
                label="债权主体"
                rules={[{ required: true, message: '请输入' }]}
              >
                <Select
                  fieldNames={{ label: 'name', value: 'code' }}
                  disabled
                  allowClear
                  options={transferSubjectOptions}
                  placeholder="请选择"
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="type"
                label="证据类型"
                rules={[{ required: true, message: '请选择' }]}
              >
                <Select allowClear options={typeOptions} placeholder="请选择" />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item {...ItemLayout} name="remark" label="备注">
                <TextArea
                  rows={4}
                  showCount
                  maxLength={500}
                  allowClear
                  placeholder="请输入"
                />
              </Form.Item>
            </Col>
            <Col span={24}>
              <FragmentUpload
                labelName={'证据附件'}
                uploadExtra={'支持.zip、.pdf、.png、.jpg、.jpeg格式附件'}
                acceptType={['.png', '.jpeg', '.jpg', '.png', '.pdf', '.zip']}
                uploadItemLayout={{ ...ItemLayout }}
                isDownload
                handleloading={handleloading}
                handleClickDownload={handleClickDownload}
              />
            </Col>
          </Row>
        </Form>
      </Modal>
    </>
  );
};
export default UploadModal;
