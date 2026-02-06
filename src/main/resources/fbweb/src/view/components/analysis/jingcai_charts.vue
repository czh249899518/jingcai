<template>
  <div>
    <Row>
      <Col span="2">
        <Dropdown @on-click="choose($event)" placement="bottom-start" transfer trigger="click">
          <Button type="primary">
            选择赛事
            <Icon type="ios-arrow-down"></Icon>
          </Button>
          <DropdownMenu slot="list">
            <DropdownItem v-for="(item,index) in data1" :key='index' :name='index+"|"+item.match_code'>
              {{item.match_idx}}|<span style="color: #2D8CF0;">{{item.match_team}}</span>|{{item.match_time}}
            </DropdownItem>
          </DropdownMenu>
        </Dropdown>
      </Col>
      <Col span="2">
        <DatePicker :value="today" format="yyyy年MM月dd日" type="date" @on-change="dateChange($event)"
                    placeholder="Select date"></DatePicker>
      </Col>
      <Col span="16">&nbsp;</Col>
      <Col span="4">
        <Button type="primary" @click="showlabels">
          显示数值
        </Button>
        &nbsp;
        <Button type="primary" @click="showpeilv">
          显示赔率
        </Button>
      </Col>
    </Row>
    <Row :gutter="16">
      <Col>
        <br/>
        <h1><span style="color: #2D8CF0;">{{currDataPeilv.match_code}}</span>|{{currDataPeilv.match_idx}}|<span
          style="color: #2D8CF0;">{{currDataPeilv.match_team}}</span>|{{currData.match_time}}|比分：<span
          style="color: orangered;margin-left: 20px;">{{score}}</span>|<span style="color: indianred">胜:{{currDataPeilv.oddsWin}}    平:{{currDataPeilv.oddsDraw}}    负:{{currDataPeilv.oddsLose}}</span>
          <a :href="'https://odds.500.com/fenxi/shuju-' + currDataPeilv.match_code + '.shtml'" target="_blank">[500分析]</a>
          <a :href="'https://odds.500.com/fenxi/ouzhi-' + currDataPeilv.match_code + '.shtml'" target="_blank">[500欧指]</a>
          <a :href="'https://www.okooo.com/jingcai/'" target="_blank">[澳客]</a>
        </h1>
      </Col>
      <Col span="24">
        <Divider/>
      </Col>
    </Row>
    <Row :gutter="16" v-if="jcdata_cp_now.length>0 || jcdata_js_now.length>0">
      <Col span="12" v-if="jcdata_cp_now.length>0">
        <Card>
          <p slot="title">
            <Icon type="ios-film-outline"></Icon>
            注意初盘交叉可能（初盘赔率：<span style="color: red;">{{odds_cp.oddsWin}}  |</span><span style="color: green;">  {{odds_cp.oddsDraw}}  |  </span><span
            style="color: blue;">{{odds_cp.oddsLose}}</span>）<span style="color: red;">{{odds_cp.matchtype}}</span>
          </p>
          <p slot="extra">
            交叉列表
          </p>
          <Table :columns="jc_col" :data="jcdata_cp_now" stripe></Table>
        </Card>
      </Col>
      <Col span="12" v-if="jcdata_js_now.length>0">
        <Card>
          <p slot="title">
            <Icon type="ios-film-outline"></Icon>
            注意即时盘交叉可能（即时赔率：<span style="color: red;">{{odds_js.oddsWin}}  |</span><span style="color: green;">  {{odds_js.oddsDraw}}  |  </span><span
            style="color: blue;">{{odds_js.oddsLose}}</span>）
          </p>
          <p slot="extra">
            交叉列表
          </p>
          <Table :columns="jc_col" :data="jcdata_js_now" stripe></Table>
        </Card>
      </Col>

      <Col span="24">
        <Divider/>
      </Col>
    </Row>
    <Row  :gutter="16" v-show="showPeilv">
    	<Col>
    		<Card>
	  			<Select v-model="company5" @on-change="changecomp($event,5)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    		<Card shadow>
    			<div ref="dom5" style="height: 310px;"></div>
    		</Card>
    	</Col>
    </Row>

    <Row>
      <Col>
        <Card shadow>
          <div ref="dom" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="t40" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domlisan" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domlisan2" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="dom2" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domfrq" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domrq" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domfx" style="height: 310px;"></div>
        </Card>
      </Col>
      <Col>
        <Card shadow>
          <div ref="domfxrq" style="height: 310px;"></div>
        </Card>
      </Col>
    </Row>

    <Row>
      <Col span="24" v-if="pipeidata.length>0">
        <Card>
          <p slot="title">
            <Icon type="ios-film-outline"></Icon>
            即时赔率：<span style="color: red;">{{currDataPeilv.oddsWin}}  |</span><span style="color: green;">  {{currDataPeilv.oddsDraw}}  |  </span><span
            style="color: blue;">{{currDataPeilv.oddsLose}}</span>
          </p>
          <p slot="extra">
            {{yucemsg}} <span style="color: red;font-weight: 1800;">|</span> 历史同赔-查询是否包含同曲线
          </p>
          <Table :columns="pipeicol" :data="pipeidata" ></Table>
        </Card>
      </Col>
      <Col span="24">
        <Divider/>
      </Col>
    </Row>


  </div>
</template>

<script>
  import echarts from 'echarts'
  import { on, off } from '@/libs/tools'

  export default {
    name: 'serviceRequests',
    data () {
      return {
        jcdata_cp: [],//交叉数据
        jcdata_js: [],//交叉数据
        historydata: [],//历史同赔数据，便于查看盘型
        jcdata_cp_now: [],//交叉数据
        jcdata_js_now: [],//交叉数据
        pipeidata:[],
        yucemsg:'',
        odds_cp: {},
        odds_js: {},
        company5:'竞彩官方',
        companys:null,
        curmatchOdds: {},
        showlabel: false,
        showPeilv: true,
        pipeicol:[
          {
            title: '编号',
            key: 'match_code'
          },
          {
            title: '序号',
            key: 'match_idx',
            width: 200,
            render: (h, params) => {
              return h('a', {
                props: {
                  href: '#'
                },
                on: {
                  click: () => {
                    this.jump(params.row.match_code)
                  }
                }
              }, params.row.match_idx)
            }
          },
          {
            title: '对阵双方',
            key: 'match_team'
          },
          {
            title: '胜赔率',
            key: 'odds_win'
          },
          {
            title: '平赔率',
            key: 'odds_draw'
          },
          {
            title: '负赔率',
            key: 'odds_lose'
          },
          {
            title: '胜凯利',
            key: 'kl_win'
          },
          {
            title: '平凯利',
            key: 'kl_draw'
          },
          {
            title: '负凯利',
            key: 'kl_lose'
          },
          {
            title: '比赛结果  ',
            key: 'score_desc',
            render: (h, params) => {
              return h('span', {
                style: {
                  color: 'red'
                }
              }, params.row.score_desc)
            }
          }
        ],

        jc_col: [
          {
            title: '编号',
            key: 'match_code'
          },
          {
            title: '序号',
            key: 'matchidx',
            width: 200,
            render: (h, params) => {
              return h('a', {
                props: {
                  href: '#'
                },
                on: {
                  click: () => {
                    this.jump(params.row.match_code)
                  }
                }
              }, params.row.matchidx)
            }
          },
          {
            title: '对阵',
            width: 200,
            key: 'team'
          },
          {
            title: '类型',
            key: 'matchtype'
          },
          {
            title: '让球',
            key: 'rqnum',
            render: (h, params) => {
              var msg = params.row.rqnum
              var cl = 'green'
              if (msg > 0) {
                msg = '+' + msg
                cl = 'red'
              }
              return h('span', {
                style: {
                  color: cl
                }
              }, msg)
            }
          },
          {
            title: '胜赔',
            key: 'oddsWin',
            render: (h, params) => {
              return h('span', {
                style: {
                  color: 'red'
                }
              }, params.row.oddsWin)
            }
          },
          {
            title: '平赔',
            key: 'oddsDraw',
            render: (h, params) => {
              return h('span', {
                style: {
                  color: 'green'
                }
              }, params.row.oddsDraw)
            }
          },
          {
            title: '负赔',
            key: 'oddsLose',
            render: (h, params) => {
              return h('span', {
                style: {
                  color: 'blue'
                }
              }, params.row.oddsLose)
            }
          },
          {
            title: '比分',
            key: 'scroe',
            render: (h, params) => {
              return h('span', {
                style: {
                  color: 'red'
                }
              }, params.row.scroe)
            }
          }
        ],
        dom: null,
        dom2: null,
        t40: null,
        domrq: null,
        domlisan: null,
        domlisan2: null,
        domfrq: null,
        domfx: null,
        domfxrq: null,
        dom5: null,
        data1: [],
        currData:{},
        currDataPeilv: {
          oddsWin:-1,
          oddsDraw:-1,
          oddsLose:-1

        },
        cqs: [],
        loading: false,
        today: '',
        score: '',
        op: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '最终统计占比'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              type: 'value',
              max: 100
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },




        op40: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '热门公司最终统计占比'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              type: 'value',
              max: 100
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        op2: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: ''
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              max: 100,
              min: 0,
              splitNumber: 10
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        oplisan: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '离散波动'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              max: 100,
              min: 0,
              splitNumber: 10
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        oplisan2: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '离散度波动'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              max: 100,
              min: 0,
              splitNumber: 10
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        oprq: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '让球公司波动'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              max: 100,
              min: 0,
              splitNumber: 10
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        domfrqop: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '反让球走势'
          },
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'cross',
              label: {
                backgroundColor: '#6a7985'
              }
            }
          },
          grid: {
            top: '3%',
            left: '1.2%',
            right: '1%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: [
            {
              type: 'category',
              boundaryGap: false,
              data: []
            }
          ],
          yAxis: [
            {
              type: 'value',
              max: 100
            }
          ],
          series: [
            {
              name: '胜支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'red',
                  label: { show: false }
                }
              }
            },
            {
              name: '平支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'green',
                  label: { show: false }
                }
              }
            },
            {
              name: '负支持',
              type: 'line',
              data: [],
              itemStyle: {
                normal: {
                  color: 'blue',
                  label: { show: false }
                }
              }
            }
          ]
        },
        domfxop: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '放血算法'
          },
          tooltip: {trigger: 'axis',axisPointer: {type: 'cross',label: {backgroundColor: '#6a7985'}}},
          grid: {top: '3%',left: '1.2%',right: '1%',bottom: '3%',containLabel: true},
          xAxis: [{type: 'category',boundaryGap: false,data: []}],
          yAxis: [{type: 'value',max: 100}],
          series: [
            {name: '胜支持', type: 'line',data: [],itemStyle: {normal: {color: 'red',label: { show: false }}}},
            {name: '平支持',type: 'line',data: [],itemStyle: {normal: {color: 'green',label: { show: false }}}},
            {name: '负支持',type: 'line',data: [],itemStyle: {normal: {color: 'blue',label: { show: false }}}},
            {name: '胜排除', type: 'line',data: [],itemStyle: {normal: {color: '#FF6100',label: { show: false }}}},
            {name: '平排除',type: 'line',data: [],itemStyle: {normal: {color: '#BDFCC9',label: { show: false }}}},
            {name: '负排除',type: 'line',data: [],itemStyle: {normal: {color: '#B0E0E6',label: { show: false }}}}
          ]
        },
        domfxrqop: {
          title: {
            y: 'bottom',
            backgroundColor: 'rgba(0,0,0,0)',
            borderColor: '#ccc',       // 标题边框颜色
            borderWidth: 0,            // 标题边框线宽，单位px，默认为0（无边框）
            padding: 5,                // 标题内边距，单位px，默认各方向内边距为5，
            itemGap: 10,               // 主副标题纵向间隔，单位px，默认为10，
            textStyle: {
              fontSize: 18,
              fontWeight: 'bolder',
              color: '#ff6666'          // 主标题文字颜色
            },
            text: '放血算法-让球'
          },
          tooltip: {trigger: 'axis',axisPointer: {type: 'cross',label: {backgroundColor: '#6a7985'}}},
          grid: {top: '3%',left: '1.2%',right: '1%',bottom: '3%',containLabel: true},
          xAxis: [{type: 'category',boundaryGap: false,data: []}],
          yAxis: [{type: 'value',max: 100}],
          series: [
            {name: '胜支持', type: 'line',data: [],itemStyle: {normal: {color: 'red',label: { show: false }}}},
            {name: '平支持',type: 'line',data: [],itemStyle: {normal: {color: 'green',label: { show: false }}}},
            {name: '负支持',type: 'line',data: [],itemStyle: {normal: {color: 'blue',label: { show: false }}}},
            {name: '胜排除', type: 'line',data: [],itemStyle: {normal: {color: '#FF6100',label: { show: false }}}},
            {name: '平排除',type: 'line',data: [],itemStyle: {normal: {color: '#BDFCC9',label: { show: false }}}},
            {name: '负排除',type: 'line',data: [],itemStyle: {normal: {color: '#B0E0E6',label: { show: false }}}}
          ]
        }
      }
    },
    created () {
      var _this = this
      var date = new Date()
      var y = date.getFullYear()
      var m = date.getMonth() + 1
      m = m < 10 ? '0' + m : m
      var d = date.getDate()
      d = d < 10 ? ('0' + d) : d
      _this.today = y + '' + m + '' + d
      _this.getJcData()
//				_this.fillDropDown();
    },
    methods: {
      resize () {
//    this.dom.resize()
      },
      changecomp: function(v, n){
      	var self = this
      	switch(n){
      		case 5:
      			self.fillTablePl(self.currData.match_code,self.company5,self.dom5)
      			break;
      	}
      },
      fillCompany: function(){
      	var self = this
      	this.$get("companys", {"matchIdx":self.today}).then(res => {
      		if(res.data.data == undefined || res.data.data.length == 0){
      			this.$Notice.warning({
                      title: '',
                      desc: '未查询到'+self.today+"数据"
                  });
      			return
      		}
      	    self.companys = res.data.data
      	    self.company5 = res.data.data[0].company
      	    self.dom5 = echarts.init(self.$refs.dom5)
      	    self.fillTablePl(self.currData.match_code,self.company5,self.dom5)
      	}).catch(err => {
      	  console.log(err)
      	})
      },
      fillTablePl: function(code,comp,dom){
          var self = this
          var _option = self.cloneObj(self.op)

          _option.xAxis[0].data=[]
          _option.series[0].data=[]
          _option.series[1].data=[]
          _option.series[2].data=[]

          this.$get("ouzhibycompany", {matchcode:code,company:comp}).then(res => {
            var _data = res.data.data
    //				console.log(_data)
            _data.forEach(function (c) {
              var d = new Date(c.createDate);
              c.createDate = (d.getHours()) + ":" + (d.getMinutes())
              _option.xAxis[0].data.push(c.createDate)
              _option.series[0].data.push(c.oddsWin)
              _option.series[1].data.push(c.oddsDraw)
              _option.series[2].data.push(c.oddsLose)
              _option.yAxis[0].max=Math.ceil(c.oddsWin>c.oddsDraw?(c.oddsWin>c.oddsLose?c.oddsWin:c.oddsLose):(c.oddsDraw>c.oddsLose?c.oddsDraw:c.oddsLose))+1
    //		      on(window, 'resize', self.resize())
            })
            _option.yAxis[0].min=1
            _option.title.text='赔率走势'
            if(self.dom5!=null){
                self.dom5.setOption(_option)
            }

          })
        },
        cloneObj: function(obj){
        	var str, newobj = obj.constructor === Array ? [] : {};
        	if(typeof obj !== 'object'){
        	    return;
        	} else if(window.JSON){
        	    str = JSON.stringify(obj), //序列化对象
        	 	newobj = JSON.parse(str); //还原
        	} else {
        	    for(var i in obj){
        	        newobj[i] = typeof obj[i] === 'object' ? cloneObj(obj[i]) : obj[i];
        	    }
        	}
        	return newobj;
        },
      dateChange: function (a) {
        this.today = a.replace('年', '').replace('月', '').replace('日', '')
        this.getJcData()
      },
      getJcData: function () {
        var self = this
        this.$get(this.OLDAPI_URL+'jiaochapan', { 'matchIdx': self.today }).then(res => {
          if (res.data.data == undefined || res.data.data.length == 0) {
            return
          }
          self.jcdata_cp = res.data.data.chupan
          self.jcdata_js = res.data.data.jspan
          self.fillDropDown()
        }).catch(err => {
          console.log(err)
        })
      },
      fillDropDown: function () {
        var self = this
        this.$get(this.OLDAPI_URL+'matchs', { 'matchIdx': self.today }).then(res => {
          if (res.data.data == undefined || res.data.data.length == 0) {
            this.$Notice.warning({
              title: '',
              desc: '未查询到' + self.today + '数据'
            })
            return
          }
          self.data1 = res.data.data
          self.currData = res.data.data[0]
          self.fillTable(self.currData.match_code)
          self.pipeiMatch(self.currData.match_code)
          self.fillCompany()
        }).catch(err => {
          console.log(err)
        })
      },
      jump: function (code) {
        var self = this
        self.data1.forEach(function (c) {
          if (c.match_code == code) {
            self.currData = c
            return
          }
        })
        self.fillTable(code)
      },
      choose: function (name) {
        var self = this
        var idx = parseInt(name.split('|')[0])
        var code = name.split('|')[1]
        self.currData = self.data1[idx]
        self.fillTable(code)
        self.pipeiMatch(code)
      },
      cq: function (name) {
        var self = this
        self.today = name
        self.fillDropDown()
      },
      showpeilv: function () {
        var self = this
        var flag = !self.showPeilv
        self.showPeilv = flag
      },
      showlabels: function () {
        var self = this
        var flag = !self.showlabel
        self.showlabel = flag

        self.op.series[0].itemStyle.normal.label.show = flag
        self.op.series[1].itemStyle.normal.label.show = flag
        self.op.series[2].itemStyle.normal.label.show = flag

        self.op2.series[0].itemStyle.normal.label.show = flag
        self.op2.series[1].itemStyle.normal.label.show = flag
        self.op2.series[2].itemStyle.normal.label.show = flag

        self.op40.series[0].itemStyle.normal.label.show = flag
        self.op40.series[1].itemStyle.normal.label.show = flag
        self.op40.series[2].itemStyle.normal.label.show = flag

        self.oplisan.series[0].itemStyle.normal.label.show = flag
        self.oplisan.series[1].itemStyle.normal.label.show = flag
        self.oplisan.series[2].itemStyle.normal.label.show = flag

        self.oplisan2.series[0].itemStyle.normal.label.show = flag
        self.oplisan2.series[1].itemStyle.normal.label.show = flag
        self.oplisan2.series[2].itemStyle.normal.label.show = flag

        self.oprq.series[0].itemStyle.normal.label.show = flag
        self.oprq.series[1].itemStyle.normal.label.show = flag
        self.oprq.series[2].itemStyle.normal.label.show = flag

        self.domfrqop.series[0].itemStyle.normal.label.show = flag
        self.domfrqop.series[1].itemStyle.normal.label.show = flag
        self.domfrqop.series[2].itemStyle.normal.label.show = flag

        self.domfxop.series[0].itemStyle.normal.label.show = flag
        self.domfxop.series[1].itemStyle.normal.label.show = flag
        self.domfxop.series[2].itemStyle.normal.label.show = flag
        self.domfxop.series[3].itemStyle.normal.label.show = flag
        self.domfxop.series[4].itemStyle.normal.label.show = flag
        self.domfxop.series[5].itemStyle.normal.label.show = flag

        self.domfxrqop.series[0].itemStyle.normal.label.show = flag
        self.domfxrqop.series[1].itemStyle.normal.label.show = flag
        self.domfxrqop.series[2].itemStyle.normal.label.show = flag
        self.domfxrqop.series[3].itemStyle.normal.label.show = flag
        self.domfxrqop.series[4].itemStyle.normal.label.show = flag
        self.domfxrqop.series[5].itemStyle.normal.label.show = flag

        self.dom = echarts.init(self.$refs.dom)
        self.dom.setOption(self.op)
        self.t40 = echarts.init(self.$refs.t40)
        self.t40.setOption(self.op40)
        self.dom2 = echarts.init(self.$refs.dom2)
        self.dom2.setOption(self.op2)
        self.domrq = echarts.init(self.$refs.domrq)
        self.domrq.setOption(self.oprq)
        self.domfrq = echarts.init(self.$refs.domfrq)
        self.domfrq.setOption(self.domfrqop)
        self.domlisan = echarts.init(self.$refs.domlisan)
        self.domlisan.setOption(self.oplisan)
        self.domlisan2 = echarts.init(self.$refs.domlisan2)
        self.domlisan2.setOption(self.oplisan2)

        self.domfx = echarts.init(self.$refs.domfx)
        self.domfx.setOption(self.domfxop)
        self.domfxrq = echarts.init(self.$refs.domfxrq)
        self.domfxrq.setOption(self.domfxrqop)
        //end showlabel
      },
      fillTable: function (code) {
        var self = this
        self.fillTablePl(self.currData.match_code,self.company5,self.dom5) // 先刷新赔率

        self.op.xAxis[0].data = []
        self.op.series[0].data = []
        self.op.series[1].data = []
        self.op.series[2].data = []

        self.op2.xAxis[0].data = []
        self.op2.series[0].data = []
        self.op2.series[1].data = []
        self.op2.series[2].data = []

        self.op40.xAxis[0].data = []
        self.op40.series[0].data = []
        self.op40.series[1].data = []
        self.op40.series[2].data = []

        self.oplisan.xAxis[0].data = []
        self.oplisan.series[0].data = []
        self.oplisan.series[1].data = []
        self.oplisan.series[2].data = []

        self.oplisan2.xAxis[0].data = []
        self.oplisan2.series[0].data = []
        self.oplisan2.series[1].data = []
        self.oplisan2.series[2].data = []

        self.oprq.xAxis[0].data = []
        self.oprq.series[0].data = []
        self.oprq.series[1].data = []
        self.oprq.series[2].data = []

        self.domfrqop.xAxis[0].data = []
        self.domfrqop.series[0].data = []
        self.domfrqop.series[1].data = []
        self.domfrqop.series[2].data = []

        self.domfxop.xAxis[0].data = []
        self.domfxop.series[0].data = []
        self.domfxop.series[1].data = []
        self.domfxop.series[2].data = []
        self.domfxop.series[3].data = []
        self.domfxop.series[4].data = []
        self.domfxop.series[5].data = []

        self.domfxrqop.xAxis[0].data = []
        self.domfxrqop.series[0].data = []
        self.domfxrqop.series[1].data = []
        self.domfxrqop.series[2].data = []
        self.domfxrqop.series[3].data = []
        self.domfxrqop.series[4].data = []
        self.domfxrqop.series[5].data = []

        this.$get(this.OLDAPI_URL+'queryResultByCode', { matchCode: code }).then(res => {
          var _data = res.data.data
          if (_data.length> 0) {
            self.currDataPeilv.oddsWin= _data[_data.length - 1].jcplWin
            self.currDataPeilv.oddsDraw = _data[_data.length- 1].jcplDraw
            self.currDataPeilv.oddsLose= _data[_data.length - 1].jcplLose

            self.currDataPeilv.match_code = _data[_data.length - 1].matchCode
            self.currDataPeilv.match_idx = _data[_data.length - 1].matchIdx
            self.currDataPeilv.match_team = _data[_data.length - 1].matchTeams

          }

          _data.forEach(function (c) {
            var d = new Date(c.createDate)
            c.createDate = (d.getHours()) + ':' + (d.getMinutes())
            self.op.xAxis[0].data.push(c.createDate)
            self.op.series[0].data.push(c.zztjzbWin)
            self.op.series[1].data.push(c.zztjzbDraw)
            self.op.series[2].data.push(c.zztjzbLose)
            self.op.yAxis[0].max = Math.ceil(c.zztjzbWin > c.zztjzbDraw ? (c.zztjzbWin > c.zztjzbLose ? c.zztjzbWin : c.zztjzbLose) : (c.zztjzbDraw > c.zztjzbLose ? c.zztjzbDraw : c.zztjzbLose)) + 10

            self.op40.xAxis[0].data.push(c.createDate)
            self.op40.series[0].data.push(c.zztjzb40Win)
            self.op40.series[1].data.push(c.zztjzb40Draw)
            self.op40.series[2].data.push(c.zztjzb40Lose)
            self.op40.yAxis[0].max = Math.ceil(c.zztjzb40Win > c.zztjzb40Draw ? (c.zztjzb40Win > c.zztjzb40Lose ? c.zztjzb40Win : c.zztjzb40Lose) : (c.zztjzb40Draw > c.zztjzb40Lose ? c.zztjzb40Draw : c.zztjzb40Lose)) + 10

            self.op2.title.text = '让(' + c.rqNum + ')球'
            self.op2.xAxis[0].data.push(c.createDate)
            self.op2.series[0].data.push(c.rqzztjzbWin)
            self.op2.series[1].data.push(c.rqzztjzbDraw)
            self.op2.series[2].data.push(c.rqzztjzbLose)
            self.op2.yAxis[0].max = Math.ceil(c.rqzztjzbWin > c.rqzztjzbDraw ? (c.rqzztjzbWin > c.rqzztjzbLose ? c.rqzztjzbWin : c.rqzztjzbLose) : (c.rqzztjzbDraw > c.rqzztjzbLose ? c.rqzztjzbDraw : c.rqzztjzbLose)) + 10

            self.oprq.xAxis[0].data.push(c.createDate)
            self.oprq.series[0].data.push(c.zztjzbRqgsWin)
            self.oprq.series[1].data.push(c.zztjzbRqgsDraw)
            self.oprq.series[2].data.push(c.zztjzbRqgsLose)
            self.oprq.yAxis[0].max = Math.ceil(c.zztjzbRqgsWin > c.zztjzbRqgsDraw ? (c.zztjzbRqgsWin > c.zztjzbRqgsLose ? c.zztjzbRqgsWin : c.zztjzbRqgsLose) : (c.zztjzbRqgsDraw > c.zztjzbRqgsLose ? c.zztjzbRqgsDraw : c.zztjzbRqgsLose)) + 10

            self.domfrqop.title.text = '反让(' + c.frqNum + ')球走势'
            self.domfrqop.xAxis[0].data.push(c.createDate)
            self.domfrqop.series[0].data.push(c.frqzztjzbWin)
            self.domfrqop.series[1].data.push(c.frqzztjzbDraw)
            self.domfrqop.series[2].data.push(c.frqzztjzbLose)
            self.domfrqop.yAxis[0].max = Math.ceil(c.frqzztjzbWin > c.frqzztjzbDraw ? (c.frqzztjzbWin > c.frqzztjzbLose ? c.frqzztjzbWin : c.frqzztjzbLose) : (c.frqzztjzbDraw > c.frqzztjzbLose ? c.frqzztjzbDraw : c.frqzztjzbLose)) + 10
//		      on(window, 'resize', self.resize())
          })
          self.dom = echarts.init(self.$refs.dom)
          self.dom.setOption(self.op)
          self.t40 = echarts.init(self.$refs.t40)
          self.t40.setOption(self.op40)
          self.dom2 = echarts.init(self.$refs.dom2)
          self.dom2.setOption(self.op2)
          self.domrq = echarts.init(self.$refs.domrq)
          self.domrq.setOption(self.oprq)
          self.domfrq = echarts.init(self.$refs.domfrq)
          self.domfrq.setOption(self.domfrqop)
        })

        this.$get(this.OLDAPI_URL+'queryLisanByCode', { matchCode: code }).then(res => {
          var _data = res.data.data
//				console.log(_data)
          _data.forEach(function (c) {
            var d = new Date(c.createDate)
            c.createDate = (d.getHours()) + ':' + (d.getMinutes())
            self.oplisan.xAxis[0].data.push(c.createDate)
            self.oplisan.series[0].data.push(c.tjWin)
            self.oplisan.series[1].data.push(c.tjDraw)
            self.oplisan.series[2].data.push(c.tjLose)
            self.oplisan.yAxis[0].max = Math.ceil(c.tjWin > c.tjDraw ? (c.tjWin > c.tjLose ? c.tjWin : c.tjLose) : (c.tjDraw > c.tjLose ? c.tjDraw : c.tjLose)) + 10

            self.oplisan2.xAxis[0].data.push(c.createDate)
            self.oplisan2.series[0].data.push(c.lszWin)
            self.oplisan2.series[1].data.push(c.lszDraw)
            self.oplisan2.series[2].data.push(c.lszLose)
            self.oplisan2.yAxis[0].max = Math.ceil(c.lszWin > c.lszDraw ? (c.lszWin > c.lszLose ? c.lszWin : c.lszLose) : (c.lszDraw > c.lszLose ? c.lszDraw : c.lszLose)) + 1

          })
          self.domlisan = echarts.init(self.$refs.domlisan)
          self.domlisan.setOption(self.oplisan)
          self.domlisan2 = echarts.init(self.$refs.domlisan2)
          self.domlisan2.setOption(self.oplisan2)
          on(window, 'resize', self.resize())
        })

        this.$get(this.NEWAPI_URL+'vbcal/res', { matchCode: code }).then(res => {
          var _data = res.data.data
          var maxNums = []
          self.domfxop.xAxis[0].data = _data.timeNode
          self.domfxop.series[0].data = _data.winZx
          self.domfxop.series[1].data = _data.drawZx
          self.domfxop.series[2].data = _data.loseZx
          self.domfxop.series[3].data = _data.winPc
          self.domfxop.series[4].data = _data.drawPc
          self.domfxop.series[5].data = _data.losePc
          maxNums.push(Math.max(..._data.winZx))
          maxNums.push(Math.max(..._data.drawZx))
          maxNums.push(Math.max(..._data.loseZx))
          maxNums.push(Math.max(..._data.winPc))
          maxNums.push(Math.max(..._data.drawPc))
          maxNums.push(Math.max(..._data.losePc))
          self.domfxop.yAxis[0].max = Math.max(...maxNums)


          self.domfxrqop.xAxis[0].data = _data.timeNode
          self.domfxrqop.series[0].data = _data.winZxR
          self.domfxrqop.series[1].data = _data.drawZxR
          self.domfxrqop.series[2].data = _data.loseZxR
          self.domfxrqop.series[3].data = _data.winPcR
          self.domfxrqop.series[4].data = _data.drawPcR
          self.domfxrqop.series[5].data = _data.losePcR
          maxNums = []
          maxNums.push(Math.max(..._data.winZxR))
          maxNums.push(Math.max(..._data.drawZxR))
          maxNums.push(Math.max(..._data.loseZxR))
          maxNums.push(Math.max(..._data.winPcR))
          maxNums.push(Math.max(..._data.drawPcR))
          maxNums.push(Math.max(..._data.losePcR))
          self.domfxrqop.yAxis[0].max = Math.max(...maxNums)

          self.domfx = echarts.init(self.$refs.domfx)
          self.domfx.setOption(self.domfxop)
          self.domfxrq = echarts.init(self.$refs.domfxrq)
          self.domfxrq.setOption(self.domfxrqop)
          on(window, 'resize', self.resize())
        })
        self.queryScore(code)
        //交叉盘显示
        self.jcdata_cp_now = []//交叉数据
        self.jcdata_js_now = []//交叉数据
        self.odds_cp = {}
        self.odds_js = {}
        self.jcdata_cp.forEach(function (c) {
          var flag = false
          c.forEach(function (d) {
            if (d.match_code == code) {
              self.odds_cp = d
              flag = true
            }
          })
          if (flag) {
            c.forEach(function (d) {
              if (d.match_code != code) {
                self.jcdata_cp_now.push(d)
              }
            })
          }
        })
        //交叉盘显示
        self.jcdata_js.forEach(function (c) {
          var flag = false
          c.forEach(function (d) {
            if (d.match_code == code) {
              self.odds_js = d
              flag = true
            }
          })
          if (flag) {
            c.forEach(function (d) {
              if (d.match_code != code) {
                self.jcdata_js_now.push(d)
              }
            })
          }
        })
      },
      pipeiMatch:function(code){
        var self = this
        //查询匹配的比赛
        this.$get(self.OLDAPI_URL+'historytp', { matchCode: code }).then(res => {
          if (res.data.data != null && res.data.data !== undefined) {
              self.pipeidata=res.data.data.pipeilist
              self.yucemsg=res.data.data.yuce
          }else{
            self.pipeidata=[]
          }
        })
      },
      queryScore: function (code) {
        var self = this
        this.$get(self.OLDAPI_URL+'matchResult', { matchCode: code }).then(res => {
          if (res.data.data != null && res.data.data != undefined) {
            self.score = res.data.data.scoreDesc
          } else {
            self.score = ''
          }
        })
      }
    },
    mounted () {
    },
    beforeDestroy () {
      off(window, 'resize', this.resize())
    }
  }
</script>

<style lang="less">
  .ivu-table .demo-table-info-row td {
    background-color: #87CEFA;
  }

  .ivu-table .table-info-cell-tag {
    background-color: #87CEFA;
    color: #ff0000;
  }

  .ivu-table .demo-table-info-cell-down {
    color: #32CD32;
  }

  .ivu-table td.demo-table-info-column {
    /*background-color: #5cadff;*/
    /*color: #fff;*/
  }
</style>
