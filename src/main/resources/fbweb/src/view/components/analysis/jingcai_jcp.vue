<template>
  <div>
    <Row>
      <Col span="2">
        <DatePicker :value="today" format="yyyy年MM月dd日" type="date" @on-change="dateChange($event)"
                    placeholder="Select date"></DatePicker>
      </Col>
      <Col span="24">
        <Divider/>
      </Col>
    </Row>
    <Row :gutter="16">
      <Col span="12">
        <Card>
          <p slot="title">
            <Icon type="ios-film-outline"></Icon>
            初盘交叉
          </p>
          <Table v-for="item in jcdata_cp" style="margin-bottom: 50px;" :columns="jc_col" :data="item" stripe></Table>
        </Card>
      </Col>
      <Col span="12">
        <Card>
          <p slot="title">
            <Icon type="ios-film-outline"></Icon>
            即时盘交叉
          </p>
          <Table v-for="item in jcdata_js" style="margin-bottom: 50px;" :columns="jc_col" :data="item" stripe></Table>
        </Card>
      </Col>
    </Row>
  </div>
</template>

<script>
  import { getMatchs } from '@/api/data'
  export default {
    data () {
      return {
        jcdata_cp: [],//交叉数据
        jcdata_js: [],//交叉数据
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
        ]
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
    },
    methods: {
      dateChange: function (a) {
        this.today = a.replace('年', '').replace('月', '').replace('日', '')
        this.getJcData()
      },
      getJcData: function () {
        var self = this
        this.$get('jiaochapan', { 'matchIdx': self.today }).then(res => {
          if (res.data.data == undefined || res.data.data.length == 0) {
            return
          }
          self.jcdata_cp = res.data.data.chupan
          self.jcdata_js = res.data.data.jspan
        }).catch(err => {
          console.log(err)
        })
      }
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
