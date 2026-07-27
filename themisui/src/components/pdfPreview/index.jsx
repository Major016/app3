/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-03-21 10:55:35
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-08-13 18:13:20
 * @FilePath: /themisui/src/components/pdfPreview/index.jsx
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { Button, Modal, Spin, Watermark } from 'antd';
import dayjs from 'dayjs';
import pdfjsWorker from 'pdfjs-dist/build/pdf.worker.entry';
import { memo, useCallback, useEffect, useMemo, useState } from 'react';
import { Document, Page, pdfjs } from 'react-pdf';
import { useSelector } from 'umi';

import { approvalFileGet } from '@/services/myApplicationService';

pdfjs.GlobalWorkerOptions.workerSrc = pdfjsWorker;

const options = {
  cMapPacked: true,
  cMapUrl: `https://unpkg.com/pdfjs-dist@${pdfjs.version}/cmaps/`,
  standardFontDataUrl: `https://unpkg.com/pdfjs-dist@${pdfjs.version}/standard_fonts/`,
  httpHeaders: {
    'x-themis-token': localStorage.getItem('x-themis-token'),
    'x-themis-id': localStorage.getItem('x-themis-id'),
  },
};

const PreviewModal = (props) => {
  const { previewModalVisiable, handleClickModalClose, previewUrl } = props;

  const { userInfo } = useSelector((s) => s.app);

  const [numPages, setNumPages] = useState(null);
  const [imgUrl, setImgUrl] = useState('');
  const [loading, setLoading] = useState(false);

  const watermarkName = userInfo.userName || 'Themis管理系统';
  const watermarkDate = dayjs().format('YYYYMMDD');
  const waterContent = `${watermarkName}-${watermarkDate}`;

  const onDocumentLoadSuccess = useCallback((value) => {
    setNumPages(value.numPages);
  }, []);

  const closeModal = useCallback(() => handleClickModalClose(), []);

  useEffect(() => {
    if (!previewModalVisiable) {
      setImgUrl('');
      setLoading(false);
    }
  }, [previewModalVisiable]);

  useEffect(() => {
    if (previewUrl.fileIdEn && previewUrl.applyNo && previewUrl.type) {
      setLoading(true);

      approvalFileGet({
        fileIdEn: previewUrl.fileIdEn,
        applyNo: previewUrl.applyNo,
      })
        .then((res) => {
          const imgType = `image/${previewUrl.type}`;
          const myBlob = new window.Blob([res.data], {
            type: imgType,
          });
          const qrUrl = window.URL.createObjectURL(myBlob);
          setImgUrl(qrUrl);
          setLoading(false);
        })
        .catch(() => {
          setLoading(false);
        });
    }
  }, [previewUrl]);

  const previewContent = useMemo(() => {
    return (
      <>
        <Watermark
          content={['仅供数禾业务使用，禁止外传！', waterContent]}
          font={{ color: 'red' }}
        >
          {typeof previewUrl === 'string' ? (
            <img
              style={{ width: '100%', height: '100%', objectFit: 'cover' }}
              src={previewUrl}
              alt=""
            />
          ) : null}

          {previewUrl.fileIdEn !== undefined ? (
            <Spin size="large" spinning={loading}>
              <img
                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                src={imgUrl}
                alt=""
              />
            </Spin>
          ) : null}

          {previewUrl.url !== undefined ? (
            <Document
              file={previewUrl}
              loading={<Spin />}
              onLoadSuccess={onDocumentLoadSuccess}
              options={options}
            >
              {Array.from(new Array(numPages), (el, index) => (
                <Page
                  key={`page_${index + 1}`}
                  pageNumber={index + 1}
                  renderAnnotationLayer={false}
                  renderTextLayer={false}
                  width={800}
                />
              ))}
            </Document>
          ) : null}
        </Watermark>
      </>
    );
  }, [previewUrl, numPages, imgUrl, loading]);

  return (
    <Modal
      maskClosable={false}
      zIndex={15000}
      className="pdf-img-preview"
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

export default memo(PreviewModal);
