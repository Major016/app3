import { Button, Form, Modal, Select } from 'antd';
import { useCallback, useMemo, useState } from 'react';
import { useSelector } from 'umi';

import FragmentUpload from '@/components/fragmentUpload';

const FileModal = (props) => {
  const {
    typeOption,
    fileModalVisiable,
    handleFileModalCancel,
    handleFileModalSubmit,
  } = props;

  const { userInfo } = useSelector((s) => s.app);

  const [fileModalForm] = Form.useForm();

  const [loading, setLoading] = useState(false);

  const formItemLayout = useMemo(() => {
    return {
      labelCol: {
        xs: { span: 12 },
        sm: { span: 7 },
      },
      wrapperCol: {
        xs: { span: 12 },
        sm: { span: 17 },
      },
    };
  }, []);

  const handleloading = (value) => {
    setLoading(value);
  };

  const onFinish = useCallback(async () => {
    try {
      const values = await fileModalForm.validateFields();

      if (values) {
        const { writType, fileIdEn } = values;

        const list = [];
        list.push({
          createdBy: userInfo.realName,
          bizType: writType,
          fileIdEn: fileIdEn.response.data,
          fileName: fileIdEn.name,
        });

        handleFileModalSubmit(...list);
        handleFileModalCancel();
      }
    } catch (error) {
      console.error(error);
    }
  }, []);

  return (
    <>
      <Modal
        title="上传"
        okText="确认"
        cancelText="取消"
        open={fileModalVisiable}
        maskClosable={false}
        footer={[
          <Button key="back" loading={loading} onClick={handleFileModalCancel}>
            取消
          </Button>,
          <Button
            key="submit"
            loading={loading}
            type="primary"
            onClick={onFinish}
          >
            确认
          </Button>,
        ]}
      >
        <Form form={fileModalForm} {...formItemLayout}>
          <Form.Item
            name="writType"
            label="文书类型"
            rules={[{ required: true, message: '请选择' }]}
          >
            <Select allowClear placeholder="请选择" options={typeOption} />
          </Form.Item>
          <FragmentUpload
            uploadExtra={'支持.pdf、.jpg、.jpeg、.png格式附件'}
            labelName={'上传'}
            acceptType={['.png', '.jpeg', '.jpg', '.png', '.pdf']}
            uploadItemLayout={{ ...formItemLayout }}
            handleloading={handleloading}
          />
        </Form>
      </Modal>
    </>
  );
};

export default FileModal;
