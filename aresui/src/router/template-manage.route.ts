const ExcelTemplate = () => import('~/pages/template-manage/excel-template.vue');
const MessageTemplate = () => import('~/pages/template-manage/message-template.vue');
const PrivateMessageTemplate = () => import('~/pages/template-manage-private/private-manage-template.vue');
const LetterTemplate = () => import('~/pages/template-manage/letter-template.vue');
const MailTemplate = () => import('~/pages/template-manage/mail-template.vue');
const SpeechTemplate = () => import('~/pages/template-manage/speech-template.vue');

export default [
  {
    path: '/template-manage/excel-template',
    name: 'excel-template',
    component: ExcelTemplate,
  },
  {
    path: '/template-manage/message-template',
    name: 'message-template',
    component: MessageTemplate,
  },
  {
    path: '/template-manage-private/private-message-template',
    name: 'private-message-template',
    component: PrivateMessageTemplate,
  },
  {
    path: '/template-manage/letter-template',
    name: 'letter-template',
    component: LetterTemplate,
  },
  {
    path: '/template-manage/mail-template',
    name: 'mail-template',
    component: MailTemplate,
  },
  {
    path: '/template-manage/speech-template',
    name: 'speech-template',
    component: SpeechTemplate,
  },
];
