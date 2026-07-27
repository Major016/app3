import * as React from 'react';
import { useOutletContext } from 'umi';
// import { render as amisRender } from 'amis';
import { render as amisRender } from '@dataseed/amis';

import amisJson from './config';

function PlanList(props) {
  const { env } = useOutletContext();
  return <div>{amisRender(amisJson, {}, env)}</div>;
}
export default PlanList;
