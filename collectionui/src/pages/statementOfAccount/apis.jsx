import { createBaseServerSchema } from '@/utils/amisHelper';
/**
 *  @description 手动触发跑批任务
 *  @param { { [T in keyof import('./components/types/statement/account').RequestJobType]: string } } payload
 *  @param {Partial<import("@dataseed/amis/lib/Schema").SchemaApi>} [schema = {}]
 */
export const triggerJobServer = (payload, schema) =>
  createBaseServerSchema(
    Object.assign(
      createBaseServerSchema({
        method: 'post',
        url: `/collectionmeasure/fee/statementAccount/runJob`,
        data: payload,
        messages: {
          success: '跑数提交成功',
          // eslint-disable-next-line no-template-curly-in-string
          fetchFailed: '请求报错',
        },
        adaptor: (_payload, response) => {
          return {
            status: response.status === 200 ? 0 : response.status,
            msg: response.message,
          };
        },
      }),
      schema,
    ),
  );
