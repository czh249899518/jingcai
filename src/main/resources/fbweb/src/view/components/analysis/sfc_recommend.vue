<template>
  <div>
  	<Row :gutter="16">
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
		            	选择大神
		            <Icon type="ios-arrow-down"></Icon>
		        </Button>
		        <DropdownMenu slot="list">
		            <DropdownItem v-for="(item,index) in data1" :key='index' :name='item.dashen'>{{item.dashen}}</DropdownItem>
		        </DropdownMenu>
		    </Dropdown>
  		</Col>
  		<Col span="6">
  			<h1>{{dashen}}</h1>
  		</Col>
    </Row>
    <Row>
    	<Col>
  			<Divider />
  		</Col>
    </Row>
    <Row>
    	<Col>
    		<Table :loading="loading" border :columns="columns" :data="tableData"></Table>
    	</Col>
    </Row>
  </div>
</template>

<script>
export default {
	data () {
	    return {
        loading:false,
        tableData: [],
        data1:[],
        cqs:[],
        mapData:{},
        dashen:'',
        today:'',
        columns: [
        {
            title: '',
            key: 'c0',
            width:300,
            fixed: 'left',
            className: 'demo-table-info-column'
        }]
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
		cq: function(name){
			var self = this
      self.today=name
			self.fillDropDown()
		},
		fillDropDown: function(){
			var self = this
			this.$get("querySfcDashen", {"matchIdx":self.today}).then(res => {
			    self.data1 = res.data.data
//			    console.log(self.data1)
					if(res.data.data != undefined && res.data.data.length > 0)
			    	self.dashen = res.data.data[0].dashen
			    self.fillData()
			}).catch(err => {
			  console.log(err)
			})
		},
		choose: function(name){
			var self = this
			self.dashen = name
			self.fillData()
		},
		fillData: function(){
			var self = this
			self.tableData= []
      self.mapData={}
      self.columns= [
        {
            title: '',
            key: 'c0',
            width:300,
            fixed: 'left',
            className: 'demo-table-info-column'
        }]
			this.$get("sfcmatchs", {"matchIdx":self.today}).then(res => {
				if(res.data.data == undefined || res.data.data.length == 0){
					this.$Notice.warning({
                    title: '',
                    desc: '未查询到'+self.today+"日数据"
                });
					return
				}
		    var _data = res.data.data
		    var idx = 0
		    _data.forEach(function (c) {
		    	self.tableData.push({
		    		c0:c.match_idx+"|"+c.match_team+"|"+c.match_time
		    	})
		    	self.mapData[c.match_code]=idx
		    	idx++
		    })
		    self.fillTable(self.dashen)
			}).catch(err => {
			  console.log(err)
			})
		},
		fillTable: function(dashen){
			var self = this
			self.loading = true
			this.$get("querySfcRecommends", {"dashen":dashen,"matchIdx":self.today}).then(res => {
				var _data = res.data.data
				var maxIdx = 0
				_data.forEach(function (c) {
					if(c.seq > maxIdx){
						self.columns.push({
							title: '第'+c.seq+'轮',
							width:150,
	            key: 'c'+c.seq
						})
						maxIdx = c.seq
					}
					self.tableData[self.mapData[c.match_code]]['c'+c.seq]=c.recommend+"|"+c.conservative+"|"+c.reason
				})
				for(var i=1; i<=maxIdx; i++){
					if(self.columns[i] != undefined)
					self.columns[i].render= (h, params) => {
						var me = this
						if(me.tableData[params.index][params.column.key] != undefined){
	        		var content = me.tableData[params.index][params.column.key].split('|')
				      return h('div', [
				      	h('span', {style: {color:'red'}},'推：'+content[0]),
				      	h('br'),
				      	h('span', {style: {color:'green'}},'保：'+content[1]),
				      	h('br'),
				      	h('span',content[2])
				      ])
			      }
					}
				}
		    self.loading = false
			}).catch(err => {
			  console.log(err)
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
        background-color: #808695;
        color: #fff;
    }
</style>
