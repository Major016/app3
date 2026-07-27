import Vue from 'vue'

import cityPlugin from './city.plugin'
import dictPlugin from './dict.plugin'
import filterPlugin from './filter.plugin'
import helperPlugin from './helper.plugin'
import validatorPlugin from './validator.plugin'
import coordinatePlugin from './coordinate.plugin'
import commonPlugin from "./common.plugin";
import MessagePlugin from "./message.plugin";

export default ({ store }) => ({
  cityPlugin,
  dictPlugin,
  filterPlugin,
  helperPlugin,
  validatorPlugin,
  coordinatePlugin,
  commonPlugin,
  MessagePlugin,
})
