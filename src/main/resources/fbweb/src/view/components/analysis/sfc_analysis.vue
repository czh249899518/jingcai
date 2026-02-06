<template>
  <div>
  	<Row>
  		<Col span="2">
  			<Dropdown @on-click="cq($event)" placement="bottom-start" transfer trigger="click">
		        <Button type="primary">
		            	选择彩期
		            <Icon type="ios-arrow-down"></Icon>
		        </Button>
		        <DropdownMenu slot="list">
		            <DropdownItem v-for="(item,index) in cqs" :key='index' :name='item.cq'>{{item.cq}}</DropdownItem>
		        </DropdownMenu>
		    </Dropdown>
  		</Col>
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
    </Row>
    <Row  :gutter="16">
    	<Col :xs="24" :sm="24" :md="13" :lg="15">
    		<h1>{{currData.match_idx}}|<span style="color: #2D8CF0;">{{currData.match_team}}</span>|{{currData.match_time}} |
          <a :href="'https://odds.500.com/fenxi/shuju-' + currData.match_code + '.shtml'" target="_blank">[500分析]</a>
          <a :href="'https://odds.500.com/fenxi/ouzhi-' + currData.match_code + '.shtml'" target="_blank">[500欧指]</a>
          <a :href="'https://www.okooo.com/zucai/'" target="_blank">[澳客]</a></h1>
        <span style="color: orangered;">{{score}}</span>
    	</Col>
<!--    	<Col :xs="24" :sm="24" :md="13" :lg="15">-->
<!--    		<Row>-->
<!--    		 <span style="color:red">推</span>：<Checkbox v-model="res[0]">胜</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[1]">平</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[2]">负</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[3]">让胜</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[4]">让平</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[5]">让负</Checkbox>&nbsp;&nbsp;-->
<!--    		 </Row>-->
<!--    		 <Row style="margin-top: 1%;">-->
<!--    		 <span style="color:green">保</span>：<Checkbox v-model="res[6]">胜</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[7]">平</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[8]">负</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[9]">让胜</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[10]">让平</Checkbox>&nbsp;&nbsp;-->
<!--    		 <Checkbox v-model="res[11]">让负</Checkbox>-->
<!--    		 </Row>-->
<!--    		 <Row style="margin-top: 1%;">-->
<!--    		 <Input v-model="desc" placeholder="写一下选择依据" style="width: 70%;margin-right: 1%;" ></Input>-->
<!--    		 <Input v-model="name" placeholder="大神留名" style="width: 10%;margin-right: 1%;" />-->
<!--    		 <Button type="primary" icon="md-bookmarks" @click="save()" style="width: 10%;margin-right: 1%;">保存</Button>-->
<!--    		 </Row>-->
<!--    	</Col>-->
    	<Col span="24">
    		<Divider />
    	</Col>
    </Row>
    <Row>
    	<Col>
    		<Table :loading="loading" stripe height="650" border :columns="columns" :data="tableData"></Table>
    	</Col>
    </Row>
  </div>
</template>

<script>
import { getMatchs } from '@/api/data'
export default {
	data () {
	    return {
        data1: [],
        currData:{},
        cqs:[],
        loading:false,
        tableData: [],
        maxIdx:1,
        today:'',
        score:'',
        columns: [
        {
            title: '',
            key: 'c0',
            width:200,
            fixed: 'left',
            className: 'demo-table-info-column'
        }],
        res:[false,false,false,false,false,false,false,false,false,false,false,false],
        desc:'',
        name:''
	    }
	},
	created() {
				var _this = this;
				_this.fillcqs()
			},
	methods:{
		fillcqs: function(){
			var self = this
			this.$get("sfccq", {}).then(res => {
		    self.cqs = res.data.data
		    self.today = res.data.data[0].cq
		    self.fillDropDown()
			}).catch(err => {
			  console.log(err)
			})
		},
		fillDropDown: function(){
			var self = this
			this.$get("sfcmatchs", {"matchIdx":self.today}).then(res => {
				if(res.data.data == undefined || res.data.data.length == 0){
					this.$Notice.warning({
                    title: '',
                    desc: '未查询到'+self.today+"数据"
                });
					return
				}
			    self.data1 = res.data.data
			    self.currData = res.data.data[0]
			    self.fillTable(self.currData.match_code)
			}).catch(err => {
			  console.log(err)
			})
		},
		choose: function(name){
			var self = this
			var idx = parseInt(name.split("|")[0])
			var code = name.split("|")[1]
			self.currData = self.data1[idx]
			self.res=[false,false,false,false,false,false,false,false,false,false,false,false]
      self.desc=''
			self.fillTable(code)
		},
		cq: function(name){
			var self = this
      self.today=name
			self.fillDropDown()
		},
		fillTable: function(code){
			var self = this
			self.loading = true
			this.$get("querySfcResultByCode", {matchCode:code}).then(res => {
				var _data = res.data.data
				var tdata = [{
					"c0":"【凯利值预警提醒】超过100.0的凯利统计",cellClassName: {}
				},{
					"c0":"【竞彩赔率】",cellClassName: {}
				},{
					"c0":"【TOP40凯利值预警】",cellClassName: {}
				},{
					"c0":"【最终统计】",cellClassName: {}
				},{
					"c0":"【TOP40最终统计】",cellClassName: {}
				},{
					"c0":"【最终统计占比】",cellClassName: {}
				},{
					"c0":"【TOP40最终统计占比】",cellClassName: {}
				},{
					"c0":"【合计最终统计占比】",cellClassName: {}
				},{
					"c0":"【让球公司凯利预警】",cellClassName: {}
				},{
					"c0":"【让球公司最终统计】",cellClassName: {}
				},{
					"c0":"【让球公司最终统计】",cellClassName: {}
				},{
					"c0":"【竞彩让球(rnum)赔率】",cellClassName: {}
				},{
					"c0":"【竞彩让球(rnum)凯利值预警】超过100.0的凯利统计",cellClassName: {}
				},{
					"c0":"【竞彩让球(rnum)最终统计】",cellClassName: {}
				},{
					"c0":"【竞彩让球(rnum)最终统计占比】",cellClassName: {}
				},{
					"c0":"【竞彩反让球(frnum)凯利值预警】超过100.0的凯利统计",cellClassName: {}
				},{
					"c0":"【竞彩反让球(frnum)最终统计】",cellClassName: {}
				},{
					"c0":"【竞彩反让球(frnum)最终统计占比】",cellClassName: {}
				}]
				self.columns = [
        {
            title: '',
            key: 'c0',
            width:200,
            fixed: 'left',
            className: 'demo-table-info-column',
            filters: [
	            {
	                label: '凯利值预警提醒',
	                value: '【凯利值预警提醒】超过100.0的凯利统计'
	            },
	            {
	                label: '最终统计',
	                value: '【最终统计】'
	            },
	            {
	                label: '最终统计占比',
	                value: '【最终统计占比】'
	            },
	            {
	                label: 'TOP40凯利值预警',
	                value: '【TOP40凯利值预警】'
	            },
	            {
	                label: 'TOP40最终统计',
	                value: '【TOP40最终统计】'
	            },
	            {
	                label: 'TOP40最终统计占比',
	                value: '【TOP40最终统计占比】'
	            },
	            {
	                label: '合计最终统计占比',
	                value: '【合计最终统计占比】'
	            },
	            {
	                label: '让球',
	                value: 'rq'
	            }
	          ],
	          filterMethod (value, row) {
	            if (value === 'rq') {
	                return row.c0.indexOf('让球') != -1;
	            }else{
	            	return row.c0 === value
	            }
            }
        }]
				var cidx = 1
				_data.forEach(function (c) {
					var d = new Date(c.createDate);
					c.createDate = (d.getMonth() + 1) + "-" + (d.getDate()) + " " + (d.getHours()) + ":" + (d.getMinutes())
					self.columns.push({
						title: '第'+cidx+'轮('+c.createDate+')',
						width:300,
            key: 'c'+cidx,
            render: (h, params) => {
//          	if(params.row[params.column.key].indexOf('|') == -1){
							if(false){
		            return h('div',{
		            	on:{
						            'click':()=>{
						            	if(false){
							            	var _d = self.tableData[params.index][params.column.key]
							            	if(_d.substring(_d.length - 1) == " "){
							            		_d = _d.substring(0,_d.length - 1)
							            	}else{
							            		_d = _d + " "
							            	}
							            	if(self.tableData[params.index].cellClassName[params.column.key] == "table-info-cell-tag"){
							            			self.tableData[params.index].cellClassName[params.column.key] = ''
							            	}else{
							            		self.tableData[params.index].cellClassName[params.column.key]='table-info-cell-tag'
							            	}
							            	self.tableData[params.index][params.column.key]=_d
						            	}
						            }
						        }
		            }, params.row[params.column.key]);
	            }else{
	            	var content = []
	            	if(params.row[params.column.key].indexOf('|') != -1)
	            		content = params.row[params.column.key].split('|')
	            	else{
	            		content = params.row[params.column.key].split('】，')
	            		while(content.length < 3){
	            			content.push('')
	            		}
	            		for(var i=0; i<3 ;i++){
	            			if(content[i].length>0)
	            				content[i] = content[i]+'】'
	            		}
	            	}
	            	var colors = ['','','']
	            	if(params.index!=1 && params.index!=8 && params.index!=4
	            		&& params.index!=9 && params.index!=12 && params.index!=0
                  && content[0].split('：')[1]!=null
                  && content[1].split('：')[1]!=null
                  && content[2].split('：')[1]!=null){
		            	var n0 = parseFloat(content[0].split('：')[1].replace('%',''))
		            	var n1 = parseFloat(content[1].split('：')[1].replace('%',''))
		            	var n2 = parseFloat(content[2].split('：')[1].replace('%',''))
		            	var nums = [n0,n1,n2]
		            	var m = {}
		            	m[n0] = 0
		            	m[n1] = 1
		            	m[n2] = 2
		            	var compare = function (x, y) {//比较函数
									    if (x < y) {
									        return -1;
									    } else if (x > y) {
									        return 1;
									    } else {
									        return 0;
									    }
									}
		            	nums.sort(compare)
		            	colors[m[nums[2]]]='red'
		            	colors[m[nums[1]]]='blue'
		            }
		            return h('div',{
		            	on:{
						            'click':()=>{
						            	if(false){
							            	var _d = self.tableData[params.index][params.column.key]
							            	if(_d.substring(_d.length - 1) == " "){
							            		_d = _d.substring(0,_d.length - 1)
							            	}else{
							            		_d = _d + " "
							            	}
							            	if(self.tableData[params.index].cellClassName[params.column.key] == "table-info-cell-tag"){
							            			self.tableData[params.index].cellClassName[params.column.key] = ''
							            	}else{
							            		self.tableData[params.index].cellClassName[params.column.key]='table-info-cell-tag'
							            	}
							            	self.tableData[params.index][params.column.key]=_d
						            	}
						            }
						        }
		            }, [
					      	h('br'),
					      	h('span',{
					      		style:{
					      			color:colors[0]
					      		}
					      	},content[0]),
					      	h('br'),
					      	h('span',{
					      		style:{
					      			color:colors[1]
					      		}
					      	}, content[1]),
					      	h('br'),
					      	h('span',{
					      		style:{
					      			color:colors[2]
					      		}
					      	},content[2])
					      ]);
	            }
            }
					})

					tdata[11]["c0"] = tdata[11]["c0"].replace('rnum',c.rqNum)
					tdata[12]["c0"] = tdata[12]["c0"].replace('rnum',c.rqNum)
					tdata[13]["c0"] = tdata[13]["c0"].replace('rnum',c.rqNum)
					tdata[14]["c0"] = tdata[14]["c0"].replace('rnum',c.rqNum)

					tdata[15]["c0"] = tdata[15]["c0"].replace('frnum',c.frqNum)
					tdata[16]["c0"] = tdata[16]["c0"].replace('frnum',c.frqNum)
					tdata[17]["c0"] = tdata[17]["c0"].replace('frnum',c.frqNum)

					tdata[0]["c"+cidx] = c.klAlarmDesc
					tdata[1]["c"+cidx] = '胜：'+c.jcplWin+'|平：'+c.jcplDraw+'|负：'+c.jcplLose
					tdata[2]["c"+cidx] = c.klAlarm40Desc
					tdata[3]["c"+cidx] = '胜：'+c.zztjWin+'|平：'+c.zztjDraw+'|负：'+c.zztjLose
					tdata[4]["c"+cidx] = '胜：'+c.zztj40Win+'|平：'+c.zztj40Draw+'|负：'+c.zztj40Lose
					tdata[5]["c"+cidx] = '胜：'+c.zztjzbWin+'%|平：'+c.zztjzbDraw+'%|负：'+c.zztjzbLose+'%'
					tdata[6]["c"+cidx] = '胜：'+c.zztjzb40Win+'%|平：'+c.zztjzb40Draw+'%|负：'+c.zztjzb40Lose+'%'
					tdata[7]["c"+cidx] = '胜：'+c.total40Win+'%|平：'+c.total40Draw+'%|负：'+c.total40Lose+'%'

          tdata[8]["c"+cidx] = c.klAlarmRqgsDesc
          tdata[9]["c"+cidx] = '胜：'+c.zztjRqgsWin+'|平：'+c.zztjRqgsDraw+'|负：'+c.zztjRqgsLose
          tdata[10]["c"+cidx] = '胜：'+c.zztjzbRqgsWin+'%|平：'+c.zztjzbRqgsDraw+'%|负：'+c.zztjzbRqgsLose+'%'

					tdata[11]["c"+cidx] = '胜：'+c.rqplWin+'|平：'+c.rqplDraw+'|负：'+c.rqplLose
					tdata[12]["c"+cidx] = c.rqklyj
					tdata[13]["c"+cidx] = '胜：'+c.rqzztjWin+'|平：'+c.rqzztjDraw+'|负：'+c.rqzztjLose
					tdata[14]["c"+cidx] = '胜：'+c.rqzztjzbWin+'%|平：'+c.rqzztjzbDraw+'%|负：'+c.rqzztjzbLose+'%'
					tdata[15]["c"+cidx] = c.frqklyj
					tdata[16]["c"+cidx] = '胜：'+c.frqzztjWin+'|平：'+c.frqzztjDraw+'|负：'+c.frqzztjLose
					tdata[17]["c"+cidx] = '胜：'+c.frqzztjzbWin+'%|平：'+c.frqzztjzbDraw+'%|负：'+c.frqzztjzbLose+'%'
				//console.log(c)

					cidx++
				})
				self.maxIdx = cidx
//				console.log(tdata)
		    self.tableData = tdata
		    self.loading = false
			}).catch(err => {
			  console.log(err)
			})
			self.queryScore(code)
		},
		save:function(){
			var self = this
			var tui = ''
			var bao = ''
			if(self.name == ''){
				this.$Message.error('大神请留名');
				return;
			}
			for(var i=0; i<12; i++){
				if(self.res[i]){
					switch(i){
						case 0: tui+='胜  ';break;
						case 1: tui+='平  ';break;
						case 2: tui+='负  ';break;
						case 3: tui+='让胜  ';break;
						case 4: tui+='让平  ';break;
						case 5: tui+='让负  ';break;

						case 6: bao+='胜  ';break;
						case 7: bao+='平  ';break;
						case 8: bao+='负  ';break;
						case 9: bao+='让胜  ';break;
						case 10: bao+='让平  ';break;
						case 11: bao+='让负  ';break;
					}
				}
			}
			this.$get("saveMarks", {
				matchCode:self.currData.match_code,
				dashen:self.name,
				reason:self.desc,
				recommend:tui,
				tag:'SFC',
				conservative:bao,
				seq:self.maxIdx
			}).then(res => {
				if(res.data.code == 0)
				 this.$Message.success('保存成功');
				else
				 this.$Message.error(res.data.message);
			})
		},
		queryScore: function(code){
			var self = this
			this.$get("matchResult", {matchCode:code}).then(res => {
				if(res.data.data != null && res.data.data != undefined)
					self.score = res.data.data.scoreDesc
			})
		}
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
