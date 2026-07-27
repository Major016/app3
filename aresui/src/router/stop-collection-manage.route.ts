const CustomerStopManage = () => import('~/pages/stop-collection-manage/customer-stop-manage.vue');
const PhoneStopManage = () => import('~/pages/stop-collection-manage/phone-stop-manage.vue');
const SmsStopManage = () => import('~/pages/stop-collection-manage/sms-stop-manage.vue');

export default [
  {
    // 客户停催
    path: '/stop-collection-manage/customer-stop-manage',
    name: 'customer-stop-manage',
    component: CustomerStopManage,
  },
  {
    // 电话停催
    path: '/stop-collection-manage/phone-stop-manage',
    name: 'phone-stop-manage',
    component: PhoneStopManage,
  },
  {
    // 短信停催
    path: '/stop-collection-manage/sms-stop-manage',
    name: 'sms-stop-manage',
    component: SmsStopManage,
  }
];
