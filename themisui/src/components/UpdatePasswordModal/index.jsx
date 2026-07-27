import { Form, Input, message, Modal } from 'antd';
import md5 from 'md5';

import { useUpdatePasswordReq } from '@/services';
import { validatePassword } from '@/utils';

const UpdatePasswordModal = ({
  open = false,
  hideClose = false,
  onOk,
  onCancel,
}) => {
  const [form] = Form.useForm();
  const updatePasswordReq = useUpdatePasswordReq();

  const handleCancel = () => {
    onCancel?.();
  };
  const handleOk = async () => {
    let values;
    try {
      values = await form.validateFields();
    } catch (error) {
      console.error(error);
      return;
    }

    try {
      const params = {
        oldPassword: md5(values.oldPassword),
        newPassword: md5(values.newPassword),
      };
      await updatePasswordReq.runAsync(params);
      message.success('修改密码成功');
      onOk?.();
    } catch (error) {
      console.error(error);
      message.error(error?.message || '修改密码失败');
    }
  };

  return (
    <Modal
      open={open}
      title="修改密码"
      okText="确定"
      cancelText="取消"
      bodyStyle={{ padding: '12px 24px 12px 0' }}
      width={680}
      onOk={handleOk}
      onCancel={handleCancel}
      okButtonProps={{ loading: updatePasswordReq.loading }}
      closeIcon={!hideClose}
      cancelButtonProps={{
        style: { display: hideClose ? 'none' : 'inline-block' },
      }}
    >
      <Form
        form={form}
        labelCol={{
          flex: '110px',
        }}
        wrapperCol={{
          flex: 1,
        }}
        colon={false}
        validateTrigger="onBlur"
      >
        <Form.Item
          label="原密码"
          name="oldPassword"
          validateFirst
          required
          rules={[
            {
              required: true,
              message: '请输入密码',
            },
          ]}
        >
          <Input.Password />
        </Form.Item>
        <Form.Item
          label="新密码"
          name="newPassword"
          validateFirst
          required
          rules={[
            {
              required: true,
              message: '请输入密码',
            },
            {
              min: 8,
              max: 12,
              message: '密码长度不能小于8位大于12位',
            },
            {
              validator: validatePassword,
            },
          ]}
          extra="8-12位，必须包含“字母大小写”、“数字以及特殊字符”任三种类型"
        >
          <Input.Password />
        </Form.Item>
        <Form.Item
          label="确认新密码"
          name="password"
          validateFirst
          required
          dependencies={['newPassword']}
          rules={[
            {
              required: true,
              message: '请输入密码',
            },
            {
              min: 8,
              max: 12,
              message: '密码长度不能小于8位大于12位',
            },
            {
              validator: validatePassword,
            },
            ({ getFieldValue }) => ({
              validator(_, value) {
                if (!value || getFieldValue('newPassword') === value) {
                  return Promise.resolve();
                }
                return Promise.reject(new Error('两次输入的密码不一致'));
              },
            }),
          ]}
        >
          <Input.Password />
        </Form.Item>
      </Form>
    </Modal>
  );
};

export default UpdatePasswordModal;
