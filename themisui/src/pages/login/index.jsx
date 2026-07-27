// amis-statistic-ignore 登录页
/* eslint-disable */
import './index.less';

import { HTTP_CODE } from '@/constant/httpCode';
import {
  codeGenerate,
  faceRecognizeAgreement,
  faceRecognizeCheck,
  faceRecognizeUrl,
  loginCheck,
  useLoginReq,
} from '@/services/login';
import { LockOutlined, SafetyOutlined, UserOutlined } from '@ant-design/icons';
import { useMount } from 'ahooks';
import {
  Button,
  Checkbox,
  Col,
  Form,
  Image,
  Input,
  message,
  Row,
  Tabs,
  Tooltip,
} from 'antd';
import { Base64 } from 'js-base64';
import md5 from 'md5';
import { useCallback, useEffect, useState } from 'react';
import { history, useDispatch } from 'umi';
import shuheLogo from '../../assets/images/common/shuhe-large.png';

const { TabPane } = Tabs;
const CODE_ERR = 17000006;

const LoginPage = () => {
  const dispatch = useDispatch();
  const [form] = Form.useForm();
  const loginReq = useLoginReq({ onSuccess, onError });
  const [codeErr, setCodeErr] = useState(undefined);
  const [step, setStep] = useState('FIRST');
  const [prevStep, setPrevStep] = useState(''); // 人脸登录上一步，有两种情况，记录从第一步跳人脸的，直接回第一步，从密码账号登录的，回到密码账号登录页
  const [userName, setUserName] = useState('');
  const [chineseUserName, setChineseUserName] = useState('');

  const [loading, setLoading] = useState(false);
  const [remeberUserName, setRemeberUserName] = useState(true);
  const [remeberPwd, setRemeberPwd] = useState(false);

  const [agreementChecked, setAgreementChecked] = useState(false);
  const [agreementShow, setAgreementShow] = useState(false);
  const [remeberChecked, setRemeberChecked] = useState(true);
  const [faceAgreementObj, setFaceAgreementObj] = useState({});
  const [codeData, setCodeData] = useState({
    codeId: '',
    imgBase64: '',
  });

  useEffect(() => {
    const rememberedUser = localStorage.getItem('themis-remeber-username');
    if (rememberedUser) {
      setUserName(rememberedUser);
      form.setFieldsValue({ userName: rememberedUser, remeber: true });
      setRemeberUserName(true);
    } else {
      const rememberedUserCancel = localStorage.getItem(
        'themis-remeber-username-cancel',
      );
      if (rememberedUserCancel === 'true') {
        form.setFieldsValue({ userName: '', remeber: false });
        setRemeberUserName(false);
        setUserName('');
      } else {
        form.setFieldsValue({ remeber: true });
        setRemeberUserName(true);
      }
    }
  }, [form]);

  const onReset = () => {
    if (step === 'FIRST') {
      form.setFieldsValue({ userName: '' });
    } else {
      form.resetFields();
    }
  };

  function onSuccess(data) {
    localStorage.setItem('x-themis-token', data.token);
    localStorage.setItem('x-themis-id', data.userId);
    history.push('/welcome');
  }

  async function onError(err) {
    message.error(err.message || '登录失败');
    if (err?.code === CODE_ERR) {
      setCodeErr(CODE_ERR);
    }

    if (err?.code === CODE_ERR || codeErr === CODE_ERR) {
      try {
        const res = await codeGenerate();
        if (res.code === HTTP_CODE.SUCCESS) {
          const { codeId, imgBase64 } = res.data;
          setCodeData({
            codeId,
            imgBase64: `data:image/jpg;base64,${imgBase64}`,
          });
        } else {
          setCodeData({
            codeId: '',
            imgBase64: '',
          });
        }
      } catch (error) {
        if (error?.message) {
          message.error(error?.message);
        }
      }
    }
  }

  const handleClickCode = useCallback(async () => {
    setLoading(true);
    codeGenerate()
      .then((res) => {
        if (res.code === HTTP_CODE.SUCCESS) {
          const { codeId, imgBase64 } = res.data;
          setCodeData({
            codeId,
            imgBase64: `data:image/jpg;base64,${imgBase64}`,
          });
        }
      })
      .catch((error) => {
        message.error(error?.message || '系统异常');
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  // 上一步，回到登录第一步
  const onPrev = () => {
    setCodeData({
      codeId: '',
      imgBase64: '',
    });
    setCodeErr(undefined);
    setStep('FIRST');
  };

  // 人脸登录的上一步，如果是从第一步跳转到人脸步骤的，回到第一步，如果是从密码步骤跳转到人脸步骤的，回到密码步骤
  const onFacePrev = () => {
    setStep(prevStep);
  };

  const onChangeRemeberUserName = (e) => {
    // 记住用户名
    setRemeberUserName(e.target.checked);
  };

  const onChangeRemeberPwd = (e) => {
    // 记住密码
    setRemeberPwd(e.target.checked);
  };

  const onChangeAgreement = (e) => {
    setAgreementChecked(e.target.checked);
  };

  const viewAgreementContent = () => {
    const newWindow = window.open('', '_blank');
    if (newWindow) {
      newWindow.document.write(faceAgreementObj?.content);
      newWindow.document.close();
    } else {
      alert('无法打开新标签页，请检查浏览器设置。');
    }
  };

  const getAgreement = () => {
    setLoading(true);
    faceRecognizeAgreement()
      .then((aRes) => {
        if (aRes?.code === 17000200) {
          setStep('FACE');
          setAgreementShow(true);
          setFaceAgreementObj(aRes.data?.faceAgreement || {});
        }
      })
      .catch((e) => {
        message.error(e?.message || '系统异常！');
      })
      .finally(() => {
        setLoading(false);
      });
  };

  const onFaceLoginFirst = () => {
    form.setFieldsValue({ idNumber: '' });
    setAgreementChecked(false);
    setAgreementShow(false);
    setLoading(true);
    setChineseUserName('');
    faceRecognizeCheck({ userName })
      .then((res) => {
        setLoading(false);
        const code = res?.data?.code;
        setPrevStep('PWD');
        if (code === 15000010) {
          getAgreement();
          setStep('FACE');
          setTimeout(() => {
            message.error(
              res?.data?.msg || '姓名获取异常，请检查用户名或联系运营！',
            );
          }, 500);
        } else if (res?.data?.success) {
          const { data = {} } = res?.data || {};
          const { realName, contractSign, hasEffectiveFacePhoto } = data;
          setChineseUserName(realName);
          if (contractSign === 'NO') {
            // 展示身份信息输入页（含协议签署）
            getAgreement();
          } else if (contractSign === 'YES') {
            if (hasEffectiveFacePhoto === 'NO') {
              setAgreementShow(false);
              setStep('FACE');
            } else {
              // 调用【获取人脸识别url】接口，，跳转人脸识别页
              const reqData = {
                callbackUrl: `${window.location.origin}/themisui/loginLoading?userName=${userName}`,
                userName,
              };
              toFaceRecognize(reqData);
            }
          }
        } else {
          message.error(res?.data?.msg || '系统异常！');
        }
      })
      .catch((e) => {
        setLoading(false);
        message.error(e?.message || '系统异常！');
      });
  };

  const onFaceLogin = () => {
    form
      .validateFields()
      .then((values) => {
        const { idNumber } = values;
        if (!agreementChecked && agreementShow) {
          message.error('请勾选协议');
          return;
        }
        const reqData = {
          callbackUrl: `${window.location.origin}/themisui/loginLoading?userName=${userName}`,
          userName,
          idCard: idNumber,
        };
        if (agreementChecked && agreementShow) {
          reqData.agreeSign = 'YES';
        }
        toFaceRecognize(reqData);
      })
      .catch((errorInfo) => {});
  };

  const toFaceRecognize = (reqData) => {
    setLoading(true);
    faceRecognizeUrl(reqData)
      .then((res) => {
        if (res?.code === 17000200) {
          location.href = res?.data?.url;
        }
      })
      .catch((e) => {
        message.error(e?.message || '系统异常，请联系运营！');
      })
      .finally(() => {
        setLoading(false);
      });
  };

  useMount(() => {
    dispatch({
      type: 'app/initState',
    });
  });

  // 将用户名存在localstorage里面
  const onSetLocalUserName = (remeber, userName) => {
    if (remeber) {
      localStorage.setItem('themis-remeber-username', userName);
      // 默认是记住用户的，取消之后需要记录
      localStorage.setItem('themis-remeber-username-cancel', 'false');
    } else {
      localStorage.removeItem('themis-remeber-username');
      localStorage.setItem('themis-remeber-username-cancel', 'true');
    }
  };

  // 将密码存在localstorage里面
  const onSetLocalPwd = (remeber, pwd) => {
    if (remeber) {
      localStorage.setItem('themis-remeber-pwd', Base64.encode(pwd));
    } else {
      localStorage.removeItem('themis-remeber-pwd');
    }
  };

  const onGetLocalPwd = () => {
    const rememberPwd = localStorage.getItem('themis-remeber-pwd');
    if (rememberPwd) {
      form.setFieldsValue({
        remeberPwd: true,
        password: Base64.decode(rememberPwd),
      });
      setRemeberPwd(true);
    } else {
      form.setFieldsValue({ remeberPwd: false, password: '' });
      setRemeberPwd(false);
    }
  };

  // 登录第一步
  const onLoginFirst = () => {
    setLoading(true);
    setAgreementChecked(false);
    setAgreementShow(false);
    setChineseUserName('');
    form
      .validateFields()
      .then((values) => {
        const { userName } = values;
        onSetLocalUserName(remeberUserName, userName);
        setUserName(userName);
        form.setFieldsValue({ idNumber: '' });
        loginCheck({ userName }).then((res) => {
          const code = res?.data?.code;
          setPrevStep('FIRST');
          if (code === 15000009) {
            setStep('MOCK');
            onGetLocalPwd();
          } else if (code === 15000010) {
            setStep('FACE');
            setTimeout(() => {
              message.error(
                res?.data?.msg || '姓名获取异常，请检查用户名或联系运营！',
              );
            }, 500);
          } else if (code === 200) {
            const { data = {} } = res?.data || {};
            const { loginWay, realName, contractSign, hasEffectiveFacePhoto } =
              data;
            if (loginWay === 'FACE') {
              setChineseUserName(realName);
              if (contractSign === 'NO') {
                // 展示身份信息输入页（含协议签署）
                setLoading(true);
                faceRecognizeAgreement()
                  .then((aRes) => {
                    if (aRes?.code === 17000200) {
                      setStep('FACE');
                      setAgreementShow(true);
                      setFaceAgreementObj(aRes.data?.faceAgreement || {});
                    }
                  })
                  .catch((e) => {
                    message.error(e?.message || '系统异常！');
                  })
                  .finally(() => {
                    setLoading(false);
                  });
              } else if (contractSign === 'YES') {
                if (hasEffectiveFacePhoto === 'NO') {
                  setAgreementShow(false);
                  setStep('FACE');
                } else {
                  // 调用【获取人脸识别url】接口，，跳转人脸识别页
                  const reqData = {
                    callbackUrl: `${window.location.origin}/themisui/loginLoading?userName=${userName}`,
                    userName,
                  };
                  toFaceRecognize(reqData);
                }
              }
            } else if (loginWay === 'FACE_OR_PASSWORD') {
              setStep('PWD');
              onGetLocalPwd();
            }
          } else {
            message.error(res?.data?.msg || '系统异常！');
          }
        });
      })
      .catch((errorInfo) => {})
      .finally(() => {
        setLoading(false);
      });
  };

  // mock登录页面
  const onMockLogin = () => {
    form
      .validateFields()
      .then((values) => {
        message.error('用户名或密码错误！');
      })
      .catch((errorInfo) => {});
  };

  // 密码登录
  const onPwdLogin = () => {
    setLoading(true);
    form
      .validateFields()
      .then((values) => {
        const { password, remeberPwd } = values;
        onSetLocalPwd(remeberPwd, password);
        const params = {
          ...values,
          userName,
          codeId: codeData?.codeId,
          password: md5(password),
          loginWay: 'FACE_OR_PASSWORD',
        };
        loginReq.run(params);
      })
      .catch((errorInfo) => {})
      .finally(() => {
        setLoading(false);
      });
  };

  return (
    <section className="login-page fullScreen">
      <Row className="login-background" align="middle" justify="center">
        <Row className="login-main" align="middle" justify="center">
          <section className="login-logo">
            <img className="login-logo-img" src={shuheLogo} />
            <hr align="center" style={{ marginTop: '-65px' }} width="220px" />
            <div className="login-logo-title">Themis管理系统</div>
          </section>
          <Form
            name="basic"
            form={form}
            style={{
              maxWidth: 600,
            }}
            autoComplete="off"
            className="login-form"
            loading={loading}
          >
            <div>
              <div className="login-form-title">登录</div>
              <hr />
            </div>
            <div className="login-form-main">
              {step === 'FIRST' && (
                <div>
                  <Form.Item
                    name="userName"
                    rules={[
                      {
                        required: true,
                        message: '请输入账号!',
                      },
                    ]}
                  >
                    <Input
                      prefix={<UserOutlined className="site-form-item-icon" />}
                      placeholder="请输入账号"
                      onPressEnter={onLoginFirst}
                    />
                  </Form.Item>
                  <Form.Item
                    style={{ paddingTop: 12 }}
                    name="remeber"
                    valuePropName="checked"
                  >
                    <Checkbox onChange={onChangeRemeberUserName}>
                      记住用户名
                    </Checkbox>
                  </Form.Item>
                  <Form.Item noStyle>
                    <Row gutter={10} style={{ paddingTop: 12 }}>
                      <Col span={12}>
                        <Button block htmlType="button" onClick={onReset}>
                          重置
                        </Button>
                      </Col>
                      <Col span={12}>
                        <Button
                          block
                          type="primary"
                          loading={loading}
                          onClick={onLoginFirst}
                        >
                          下一步
                        </Button>
                      </Col>
                    </Row>
                  </Form.Item>
                </div>
              )}
              {step === 'MOCK' && (
                <div>
                  <Form.Item label="用户名">
                    <span>{userName}</span>
                  </Form.Item>
                  <Form.Item
                    name="password"
                    rules={[
                      {
                        required: true,
                        message: '请输入密码!',
                      },
                    ]}
                  >
                    <Input
                      prefix={<LockOutlined className="site-form-item-icon" />}
                      onPressEnter={onMockLogin}
                      type="password"
                      placeholder="请输入密码"
                    />
                  </Form.Item>
                  <Form.Item
                    style={{ paddingTop: 12 }}
                    name="remeberPwd"
                    valuePropName="checked"
                  >
                    <Checkbox>记住密码</Checkbox>
                  </Form.Item>
                  <Form.Item noStyle>
                    <Row gutter={10} style={{ paddingTop: 12 }}>
                      <Col span={12}>
                        <Button
                          block
                          htmlType="button"
                          loading={loading}
                          onClick={onPrev}
                        >
                          上一步
                        </Button>
                      </Col>
                      <Col span={12}>
                        <Button
                          block
                          type="primary"
                          loading={loading}
                          onClick={onMockLogin}
                        >
                          登录
                        </Button>
                      </Col>
                    </Row>
                  </Form.Item>
                </div>
              )}
              {step === 'PWD' && (
                <div>
                  <div style={{ paddingBottom: '16px' }}>
                    用户名：{userName}
                  </div>
                  <Form.Item
                    name="password"
                    rules={[
                      {
                        required: true,
                        message: '请输入密码!',
                      },
                    ]}
                  >
                    <Input
                      prefix={<LockOutlined className="site-form-item-icon" />}
                      type="password"
                      placeholder="请输入密码"
                      onPressEnter={onPwdLogin}
                    />
                  </Form.Item>
                  {codeErr === CODE_ERR && (
                    <Form.Item
                      name="code"
                      rules={[
                        {
                          required: true,
                          message: '请输入验证码!',
                        },
                      ]}
                    >
                      <Row gutter={10}>
                        <Col span={12}>
                          <Input
                            prefix={
                              <SafetyOutlined className="site-form-item-icon" />
                            }
                            placeholder="请输入验证码"
                            onPressEnter={onPwdLogin}
                          />
                        </Col>
                        <Col span={12}>
                          <Tooltip title="看不清楚换一张">
                            <Image
                              className="imageCode"
                              width={100}
                              height={40}
                              onClick={handleClickCode}
                              src={codeData?.imgBase64}
                              preview={false}
                            />
                          </Tooltip>
                        </Col>
                      </Row>
                    </Form.Item>
                  )}
                  <Form.Item
                    name="remeberPwd"
                    valuePropName="checked"
                    style={{ marginBottom: '18px' }}
                  >
                    <Checkbox onChange={onChangeRemeberPwd}>记住密码</Checkbox>
                  </Form.Item>

                  <Form.Item noStyle>
                    <Row gutter={10}>
                      <Col span={12}>
                        <Button
                          block
                          htmlType="button"
                          onClick={onPrev}
                          loading={loading}
                        >
                          上一步
                        </Button>
                      </Col>
                      <Col span={12}>
                        <Button
                          block
                          type="primary"
                          onClick={onPwdLogin}
                          loading={loading}
                        >
                          登录
                        </Button>
                      </Col>
                    </Row>
                  </Form.Item>
                  <Form.Item label="更多方式" style={{ paddingTop: '10px' }}>
                    <a
                      style={{ textDecoration: 'underline' }}
                      onClick={onFaceLoginFirst}
                    >
                      人脸登录
                    </a>
                  </Form.Item>
                </div>
              )}
              {step === 'FACE' && (
                <div>
                  <Form.Item
                    label="本人姓名"
                    tooltip="若非本人姓名，请检查用户名或联系运营人员"
                  >
                    {chineseUserName}
                  </Form.Item>
                  <Form.Item
                    name="idNumber"
                    rules={[
                      {
                        required: true,
                        message: '请输入身份证号码!',
                      },
                      {
                        pattern: /^(?:\d{15}|\d{18}|\d{17}[\dXx])$/,
                        message: '身份证格式不正确!',
                      },
                    ]}
                  >
                    <Input
                      placeholder="请输入身份证号码"
                      onPressEnter={onFaceLogin}
                    />
                  </Form.Item>

                  <Form.Item noStyle>
                    <Row gutter={10} style={{ paddingTop: 12 }}>
                      <Col span={12}>
                        <Button
                          block
                          htmlType="button"
                          onClick={onFacePrev}
                          loading={loading}
                        >
                          上一步
                        </Button>
                      </Col>
                      <Col span={12}>
                        <Button
                          block
                          type="primary"
                          loading={loading}
                          disabled={!chineseUserName}
                          onClick={onFaceLogin}
                        >
                          下一步
                        </Button>
                      </Col>
                    </Row>
                  </Form.Item>
                  {agreementShow && (
                    <Form.Item
                      style={{ paddingTop: 12 }}
                      name="agreement"
                      valuePropName="checked"
                    >
                      <Checkbox
                        checked={agreementChecked}
                        onChange={onChangeAgreement}
                      >
                        我已阅读并同意签署
                      </Checkbox>
                      <a
                        onClick={viewAgreementContent}
                        style={{ marginLeft: '-8px' }}
                      >
                        {faceAgreementObj?.name || ''}
                      </a>
                    </Form.Item>
                  )}
                </div>
              )}
            </div>
          </Form>
        </Row>
      </Row>
    </section>
  );
};

export default LoginPage;
