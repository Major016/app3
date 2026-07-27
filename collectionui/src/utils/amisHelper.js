// @ts-check

/**
 * @description 创建Base serverSchema 添加TS 类型约束
 * @template {import("@dataseed/amis").Api} T
 * @param {T} schema
 * @return {T}
 */
export function createBaseServerSchema(schema) {
  return schema;
}

/**
 * @description 给schema 添加提示类信息  添加TS 类型约束
 * @type {import("../types/amis").GetSchemaType}
 */
export function createSchemaByType(type, schema) {
  // @ts-ignore
  return Object.assign({ type }, schema);
}

/**
 * @description 给schema 添加提示类信息  添加TS 类型约束
 * @type {import("../types/amis").GetActionSchemaType}
 */
export function createActionSchemaByType(type, schema) {
  // @ts-ignore
  return Object.assign({ actionType: type }, schema);
}

/**
 * @description dialog Schema  添加TS 类型约束
 * @template { import("@dataseed/amis/lib/renderers/Dialog").DialogSchema } T
 * @param {Omit<T, 'type'>} schema
 * @returns {T}
 */
export function createDialogSchema(schema) {
  // @ts-ignore
  return {
    type: 'dialog',
    ...schema,
  };
}

/**
 * @description 创建带默认值的schema
 * @param {string} dataTemplate
 * @param {unknown} [defaultValue=undefined]
 * @returns
 */
export function createDefaultValue(dataTemplate, defaultValue = undefined) {
  const defaultStr = `|default:${defaultValue}`;
  // 匹配 ${...} 模板变量，并排除已存在 default 部分的
  const regex = /\${([^}]*)}/g;
  // 替换每个匹配的模板变量，在其末尾添加 |default:[defaultValue]
  const result = dataTemplate.replace(regex, (match, p1) => {
    // 检查是否已经有 |default
    if (!p1.includes('|default')) {
      return `\${${p1}${defaultStr}}`;
    } else {
      return match;
    }
  });
  return result;
}

/**
 * @description
 * @param {string} dataTemplate
 * @returns { string }
 * @example
 *   createNotValue('supplierCode' || "${supplierCode}"
 */
export function createNotValue(dataTemplate) {
  // 匹配 ${...} 模板变量
  const regex = /\${([^}]*)}/g;
  // 替换每个匹配的模板变量
  if (regex.test(dataTemplate)) {
    return dataTemplate.replace(regex, (match, p1) => {
      return `\${!${p1}}`;
    });
  }
  return `\${!${dataTemplate}}`;
}

/**
 * @description 创建带默认值
 * @template {Object<string, string>} T
 * @param {T} schema
 * @returns { import("../types/utils").AmisConcatDefaultType<T> }
 */
export function createObjectDefaultSchema(schema) {
  // @ts-ignore
  return Object.fromEntries(
    Object.entries(schema).map((item) => {
      const [itemKey, itemValue] = item;
      return [itemKey, createDefaultValue(itemValue)];
    }),
  );
}

/**
 * @description 创建Column内容内 过长则...
 * @template {import("@dataseed/amis/lib/renderers/Table").TableColumn} T
 * @param {Partial<T> & {name: string}} schema
 * @returns {Partial<T>}
 */
export function createColumnEllipsisSchema(schema) {
  return Object.assign(
    createSchemaByType('typography', {
      text: `\${${schema.name}}`,
      ellipsis: {
        row: 1,
        width: schema.width || 110,
      },
    }),
    schema,
  );
}

/**
 * @description 给没有值得添加默认值 用于column
 * @param {import("@dataseed/amis/lib/renderers/Table").TableColumn} schema
 * @param {string} value -显示值
 * @example
 *   createDefaultTemplate(
 *        {
 *          name: 'supplierCode',
 *          label: '通道',
 *        },
 *        '${supplierMap[supplierCode]}',
 *    )
 */
export function createDefaultTemplate(schema, value) {
  return {
    ...schema,
    type: 'container',
    body: [
      {
        type: 'tpl',
        tpl: value,
        visibleOn: value,
      },
      {
        type: 'tpl',
        tpl: '-',
        className: 'text-muted',
        visibleOn: createNotValue(value),
      },
    ],
  };
}
