import { Button, Modal, Watermark } from 'antd';
import dayjs from 'dayjs';
import { useCallback, useMemo } from 'react';
import { useSelector } from 'umi';

const PreviewModal = (props) => {
  const { previewModalVisiable, handleClickModalClose } = props;

  const { userInfo } = useSelector((s) => s.app);

  const watermarkName = userInfo.userName || 'Themis管理系统';
  const watermarkDate = dayjs().format('YYYYMMDD');
  const waterContent = `${watermarkName}-${watermarkDate}`;

  const closeModal = useCallback(() => handleClickModalClose(), []);

  const previewContent = useMemo(() => {
    return (
      <>
        <Watermark
          content={['仅供数禾业务使用，禁止外传！', waterContent]}
          font={{ color: 'red' }}
        >
          <div className="xlsxClass" />
        </Watermark>
      </>
    );
  }, []);

  return (
    <Modal
      width={900}
      open={previewModalVisiable}
      onCancel={closeModal}
      title="预览"
      footer={[<Button onClick={closeModal}>关闭</Button>]}
    >
      {previewContent}
    </Modal>
  );
};

export default PreviewModal;
