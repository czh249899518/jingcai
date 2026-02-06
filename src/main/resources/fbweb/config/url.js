import Vue from 'vue'
import env from './env'

const DEV_URL = 'http://nas.huigeprivatecloud.top:9891/rest/'
const PRO_URL = 'http://nas.huigeprivatecloud.top:9891/rest/'

Vue.prototype.NEWAPI_URL = 'http://47.92.23.173:9988/'
Vue.prototype.OLDAPI_URL = 'http://nas.huigeprivatecloud.top:9891/rest/'

export default env === 'development' ? DEV_URL : PRO_URL
