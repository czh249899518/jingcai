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
		            <DropdownItem v-for="(item,index) in data1" :key='index' :name='index+"|"+item.match_code'>{{item.match_idx}}|<span style="color: #2D8CF0;">{{item.match_team}}</span>|{{item.match_time}}</DropdownItem>
		        </DropdownMenu>
		    </Dropdown>
  		</Col>
  		<Col span="2">
          <DatePicker :value="today" format="yyyy年MM月dd日" type="date" @on-change="dateChange($event)" placeholder="Select date"></DatePicker>
  		</Col>
    </Row>
    <Row  :gutter="16">
    	<Col :xs="24" :sm="24" :md="10" :lg="8">
    		<br />
    		<h1><span style="color: #2D8CF0;">{{currData.match_code}}</span>|{{currData.match_idx}}|<span style="color: #2D8CF0;">{{currData.match_team}}</span>|{{currData.match_time}}<span style="color: orangered;margin-left: 20px;">{{score}}</span></h1>
    	</Col>
    	<Col span="24">
    		<Divider />
    	</Col>
    </Row>
    <Row>
    	<Col span="24">
    		<Card>
	  			<Select v-model="company1" @on-change="changecomp($event,1)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    	</Col>
    </Row>
    <Row  :gutter="16">
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom1" style="height: 310px;"></div>
    		</Card>
    	</Col>
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom1_rq" style="height: 310px;"></div>
    		</Card>
    	</Col>
    </Row>
    <Row style="margin-top: 20px;">
    	<Col span="24">
    		<Card>
	  			<Select v-model="company2" @on-change="changecomp($event,2)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    	</Col>
    </Row>
    <Row  :gutter="16">
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom2" style="height: 310px;"></div>
    		</Card>
    	</Col>
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom2_rq" style="height: 310px;"></div>
    		</Card>
    	</Col>
    </Row>
    <Row style="margin-top: 20px;">
    	<Col span="24">
    		<Card>
	  			<Select v-model="company3" @on-change="changecomp($event,3)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    	</Col>
    </Row>
    <Row  :gutter="16">
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom3" style="height: 310px;"></div>
    		</Card>
    	</Col>
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom3_rq" style="height: 310px;"></div>
    		</Card>
    	</Col>
    </Row>
    <Row style="margin-top: 20px;">
    	<Col span="24">
    		<Card>
	  			<Select v-model="company4" @on-change="changecomp($event,4)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    	</Col>
    </Row>
    <Row  :gutter="16">
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom4" style="height: 310px;"></div>
    		</Card>
    	</Col>
    	<Col span="12">
    		<Card shadow>
    			<div ref="dom4_rq" style="height: 310px;"></div>
    		</Card>
    	</Col>
    </Row>
    <Row  :gutter="16" style="margin-top: 20px;">
    	<Col span="12">
    		<Card>
	  			<Select v-model="company5" @on-change="changecomp($event,5)" style="width: 200px;">
	  				<Option v-for="item in companys" :value="item.company" :key="item.company">{{ item.company }}</Option>
	  			</Select>
    		</Card>
    		<Card shadow>
    			<div ref="dom5" style="height: 310px;"></div>
    		</Card>
    	</Col>
    	<Col span="12">
    		<Card shadow>
    			<Table :columns="columns" :data="tbdata" stripe></Table>
    		</Card>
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
	    	dom1: null,
	    	dom2: null,
	    	dom3: null,
	    	dom4: null,
	    	dom1_rq: null,
	    	dom2_rq: null,
	    	dom3_rq: null,
	    	dom4_rq: null,
	    	dom5: null,
        data1: [],
        currData:{},
        cqs:[],
        loading:false,
        today:'',
        company1:'Pinnacle平博',
        company2:'Pinnacle平博',
        company3:'Pinnacle平博',
        company4:'Pinnacle平博',
        company5:'Pinnacle平博',
        companys:null,
        score:'',
        columns: [
            {
                title: '公司名称',
                key: 'company'
            },
            {
                title: '胜赔',
                key: 'pl_sheng'
            },
            {
                title: '平赔',
                key: 'pl_ping'
            },
            {
                title: '负赔',
                key: 'pl_fu'
            },
            {
                title: '返还率',
                key: 'return_rates'
            },
            {
                title: '胜凯利',
                key: 'sheng_kl',
                render: (h, params) => {
                	var co = ''
                	if(params.row.sheng_kl < params.row.ping_kl && params.row.sheng_kl < params.row.fu_kl)
                		co = 'red'
                	else if(params.row.sheng_kl < params.row.ping_kl || params.row.sheng_kl < params.row.fu_kl)
                		co = 'blue'
	                return h('Span',{
	                    style: {
	                        color: co
	                    }
	                },params.row.sheng_kl)
	            	}
            },
            {
                title: '平凯利',
                key: 'ping_kl',
                render: (h, params) => {
                	var co = ''
                	if(params.row.ping_kl < params.row.sheng_kl && params.row.ping_kl < params.row.fu_kl)
                		co = 'red'
                	else if(params.row.ping_kl < params.row.sheng_kl || params.row.ping_kl < params.row.fu_kl)
                		co = 'blue'
	                return h('Span',{
	                    style: {
	                        color: co
	                    }
	                },params.row.ping_kl)
	            	}
            },
            {
                title: '负凯利',
                key: 'fu_kl',
                render: (h, params) => {
                	var co = ''
                	if(params.row.fu_kl < params.row.ping_kl && params.row.fu_kl < params.row.sheng_kl)
                		co = 'red'
                	else if(params.row.fu_kl < params.row.ping_kl || params.row.fu_kl < params.row.sheng_kl)
                		co = 'blue'
	                return h('Span',{
	                    style: {
	                        color: co
	                    }
	                },params.row.fu_kl)
	            	}
            },
            {
                title: '时间',
                key: 'last_date',
                render: (h, params) => {
	                return h('Span',params.row.last_date.substring(5,16))
	            	}
            }
        ],
        tbdata:[],
        op:{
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
            text: '凯利曲线'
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
		          max:110,
		          min:80
		        }
		      ],
		      series: [
		        {
		          name: '胜支持',
		          type: 'line',
		          data: [],
		          itemStyle: {normal: {
		            color: 'red'
		          }}
		        },
		        {
		          name: '平支持',
		          type: 'line',
		          data: [],
		          itemStyle: {normal: {
		            color: 'green'
		          }}
		        },
		        {
		          name: '负支持',
		          type: 'line',
		          data:[],
		          itemStyle: {normal: {
		            color: 'blue'
		          }}
		        }
		      ]
		    }
	    }
	},
	created() {
				var _this = this;
				var date = new Date()
        var y = date.getFullYear();  
        var m = date.getMonth() + 1;  
        m = m < 10 ? '0' + m : m;  
        var d = date.getDate();  
        d = d < 10 ? ('0' + d) : d;  
        _this.today = y + '' + m + '' + d;
				_this.fillDropDown()
			},
	methods:{
		resize () {
//    this.dom.resize()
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
	  dateChange: function(a){
			this.today = a.replace("年",'').replace("月",'').replace("日",'')
			this.fillDropDown()
		},
		changecomp: function(v, n){
			var self = this
			switch(n){
				case 1:
					self.fillTable(self.currData.match_code,self.company1,self.dom1)
					self.fillTableRq(self.currData.match_code,self.company1,self.dom1_rq)
					break;
				case 2:
					self.fillTable(self.currData.match_code,self.company2,self.dom2)
					self.fillTableRq(self.currData.match_code,self.company2,self.dom2_rq)
					break;
				case 3:
					self.fillTable(self.currData.match_code,self.company3,self.dom3)
					self.fillTableRq(self.currData.match_code,self.company3,self.dom3_rq)
					break;
				case 4:
					self.fillTable(self.currData.match_code,self.company4,self.dom4)
					self.fillTableRq(self.currData.match_code,self.company4,self.dom4_rq)
					break;
				case 5:
					self.fillTablePl(self.currData.match_code,self.company5,self.dom5)
					break;
			}
		},
		fillDropDown: function(){
			var self = this
			this.$get("matchs", {"matchIdx":self.today}).then(res => {
				if(res.data.data == undefined || res.data.data.length == 0){
					this.$Notice.warning({
                    title: '',
                    desc: '未查询到'+self.today+"数据"
                });
					return
				}
			    self.data1 = res.data.data
			    self.currData = res.data.data[0]
//			    self.fillTable(self.currData.match_code)
					self.fillTableDetail(self.currData.match_code)
					self.fillCompany()
			}).catch(err => {
			  console.log(err)
			})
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
			    self.company1 = res.data.data[0].company
			    self.company2 = res.data.data[1].company
			    self.company3 = res.data.data[2].company
			    self.company4 = res.data.data[3].company
			    self.company5 = res.data.data[0].company
			    self.dom1 = echarts.init(self.$refs.dom1)
			    self.dom2 = echarts.init(self.$refs.dom2)
			    self.dom3 = echarts.init(self.$refs.dom3)
			    self.dom4 = echarts.init(self.$refs.dom4)
			    self.dom1_rq = echarts.init(self.$refs.dom1_rq)
			    self.dom2_rq = echarts.init(self.$refs.dom2_rq)
			    self.dom3_rq = echarts.init(self.$refs.dom3_rq)
			    self.dom4_rq = echarts.init(self.$refs.dom4_rq)
			    self.dom5 = echarts.init(self.$refs.dom5)
			    self.fillTable(self.currData.match_code,self.company1,self.dom1)
			    self.fillTable(self.currData.match_code,self.company2,self.dom2)
			    self.fillTable(self.currData.match_code,self.company3,self.dom3)
			    self.fillTable(self.currData.match_code,self.company4,self.dom4)
			    self.fillTableRq(self.currData.match_code,self.company1,self.dom1_rq)
			    self.fillTableRq(self.currData.match_code,self.company2,self.dom2_rq)
			    self.fillTableRq(self.currData.match_code,self.company3,self.dom3_rq)
			    self.fillTableRq(self.currData.match_code,self.company4,self.dom4_rq)
			    self.fillTablePl(self.currData.match_code,self.company5,self.dom5)
			}).catch(err => {
			  console.log(err)
			})
		},
		choose: function(name){
			var self = this
			var idx = parseInt(name.split("|")[0])
			var code = name.split("|")[1]
			self.currData = self.data1[idx]
			self.fillTable(code,self.company1,self.dom1)
	    self.fillTable(code,self.company2,self.dom2)
	    self.fillTable(code,self.company3,self.dom3)
	    self.fillTable(code,self.company4,self.dom4)
	    self.fillTableDetail(code)
//			self.fillTable(code)
		},
		cq: function(name){
			var self = this
      self.today=name
			self.fillDropDown()
		},
		fillTable: function(code,comp,dom){
			var self = this
			var _option = self.cloneObj(self.op)
			
			_option.xAxis[0].data=[]
			_option.series[0].data=[]
			_option.series[1].data=[]
			_option.series[2].data=[]
			var rate = {
		          name: '返还率',
		          type: 'line',
		          data: [],
		          smooth:false,
		          itemStyle: {
		          	normal: {
		            	color: '#e504a8',
		            	lineStyle:{
		                width:4,
		                type:'dotted'  //'dotted'虚线 'solid'实线
	                }
		          	}
		          }
		        }
			if(_option.series.length > 3){
				_option.series[3].data=[]
			}else{
				_option.series.push(rate)
			}
			
			this.$get("ouzhibycompany", {matchcode:code,company:comp}).then(res => {
				var _data = res.data.data
//				console.log(_data)
				_data.forEach(function (c) {
					var d = new Date(c.createDate);
					c.createDate = (d.getHours()) + ":" + (d.getMinutes())
					_option.xAxis[0].data.push(c.createDate)
					_option.series[0].data.push(c.klWin*100)
					_option.series[1].data.push(c.klDraw*100)
					_option.series[2].data.push(c.klLose*100)
					_option.series[3].data.push(c.returnRates.replace('%',''))
//		      on(window, 'resize', self.resize())
				})
		    dom.setOption(_option)
			})
			self.queryScore(code)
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
		    dom.setOption(_option)
			})
		},
		fillTableRq: function(code,comp,dom){
			var self = this
			var _option = self.cloneObj(self.op)
			
			_option.xAxis[0].data=[]
			_option.series[0].data=[]
			_option.series[1].data=[]
			_option.series[2].data=[]
			
			this.$get("rqouzhibycompany", {matchcode:code,company:comp}).then(res => {
				var _data = res.data.data
//				console.log(_data)
				_data.forEach(function (c) {
					var d = new Date(c.createDate);
					c.createDate = (d.getHours()) + ":" + (d.getMinutes())
					_option.xAxis[0].data.push(c.createDate)
					_option.series[0].data.push(c.klWin*100)
					_option.series[1].data.push(c.klDraw*100)
					_option.series[2].data.push(c.klLose*100)
//		      on(window, 'resize', self.resize())
				})
				_option.title.text='让球走势('+parseInt(_data[0].rangNum)+')'
		    dom.setOption(_option)
			})
		},
		queryScore: function(code){
			var self = this
			this.$get("matchResult", {matchCode:code}).then(res => {
				if(res.data.data != null && res.data.data != undefined)
					self.score = res.data.data.scoreDesc
				else
					self.score = ''
			})
		},
		fillTableDetail: function(code){
			var self = this
			this.$get("jskl", {matchcode:code}).then(res => {
				self.tbdata = res.data.data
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
	.ivu-table .demo-table-info-row td{
        background-color: #87CEFA;
    }
    .ivu-table .table-info-cell-tag {
    		background-color: #87CEFA;
        color: #ff0000;
    }
    .ivu-table .demo-table-info-cell-down {
        color: 	#32CD32;
    }
    .ivu-table td.demo-table-info-column{
        /*background-color: #5cadff;*/
        /*color: #fff;*/
    }
</style>
