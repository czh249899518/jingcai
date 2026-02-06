<template>
  <div>
  	<Row>
  		<Col span="6">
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
    <Row>
    	<Col>
    		<br />
    		<h1>{{currData.match_idx}}|<span style="color: #2D8CF0;">{{currData.match_team}}</span>|{{currData.match_time}}</h1>
    		<Divider />
    	</Col>
    </Row>
    <Row>
    	<Col>
    		<Table :loading="loading" border :columns="columns" :data="tableData" height="700" :row-class-name="rowClassName"></Table>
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
	        loading: false,
	        currData:{},
	        tableData: [],
	        columns: [
            {
                title: '公司',
                key: 'company',
                filters: [
                    {
                        label: '竞彩官方',
                        value: '竞彩官方'
                    },
                    {
                        label: '威廉希尔',
                        value: '威廉希尔'
                    },
                    {
                        label: '立博',
                        value: '立博'
                    },
                    {
                        label: '必发',
                        value: '必发'
                    },
                    {
                        label: 'Interwetten',
                        value: 'Interwetten'
                    }
                ],
                filterMethod (value, row) {
                    return row.company == value;
                }
            },
            {
                title: '让球',
                width:50,
                key: 'rangNum',
            },
            {
                title: '胜赔',
                key: 'oddsWin',
                sortable: true
            },
            {
                title: '平赔',
                key: 'oddsDraw',
                sortable: true
            },
            {
                title: '负赔',
                key: 'oddsLose',
                sortable: true
            },
            {
                title: '胜概率',
                key: 'probWin',
                sortable: true
            },
            {
                title: '平概率',
                key: 'probDraw',
                sortable: true
            },
            {
                title: '负概率',
                key: 'probLose',
                sortable: true
            },
            {
                title: '返还率',
                key: 'returnRates',
                sortable: true
            },
            {
                title: '胜凯利',
                key: 'klWin',
                sortable: true
            },
            {
                title: '平凯利',
                key: 'klDraw',
                sortable: true
            },
            {
                title: '负凯利',
                key: 'klLose',
                sortable: true
            },
            {
                title: '下载时间',
                key: 'createDate'
            }
        ]
	    }
	},
	created() {
				var _this = this;
				_this.fillDropDown()
			},
	methods:{
		fillDropDown: function(){
			var self = this
			this.$get("sfcmatchs", {}).then(res => {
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
			self.fillTable(code)
		},
		fillTable: function(code){
			var self = this
			self.loading = true
			this.$get("querySfcRQOuzhiByCode", {matchCode:code}).then(res => {
			    self.tableData = res.data.data
			    self.loading = false
			    self.fillColor();
			}).catch(err => {
			  console.log(err)
			})
		},
		fillColor: function(){
			var self = this
			var _obj
			self.tableData.forEach(function (c) {
				var d = new Date(c.createDate);
				c.createDate = (d.getMonth() + 1) + "-" + (d.getDate()) + " " + (d.getHours()) + ":" + (d.getMinutes())
        if(c.rateSeq === 0){
          _obj = c
        } else {
        	c.cellClassName = {}
					if(c.oddsWin>_obj.oddsWin)c.cellClassName.oddsWin = 'demo-table-info-cell-up'	
					else if(c.oddsWin<_obj.oddsWin)c.cellClassName.oddsWin = 'demo-table-info-cell-down'
					if(c.oddsDraw>_obj.oddsDraw)c.cellClassName.oddsDraw = 'demo-table-info-cell-up'	
					else if(c.oddsDraw<_obj.oddsDraw)c.cellClassName.oddsDraw = 'demo-table-info-cell-down'
					if(c.oddsLose>_obj.oddsLose)c.cellClassName.oddsLose = 'demo-table-info-cell-up'	
					else if(c.oddsLose<_obj.oddsLose)c.cellClassName.oddsLose = 'demo-table-info-cell-down'
					
					if(c.probWin>_obj.probWin)c.cellClassName.probWin = 'demo-table-info-cell-up'	
					else if(c.probWin<_obj.probWin)c.cellClassName.probWin = 'demo-table-info-cell-down'
					if(c.probDraw>_obj.probDraw)c.cellClassName.probDraw = 'demo-table-info-cell-up'	
					else if(c.probDraw<_obj.probDraw)c.cellClassName.probDraw = 'demo-table-info-cell-down'
					if(c.probLose>_obj.probLose)c.cellClassName.probLose = 'demo-table-info-cell-up'	
					else if(c.probLose<_obj.probLose)c.cellClassName.probLose = 'demo-table-info-cell-down'
					
					if(c.returnRates>_obj.returnRates)c.cellClassName.returnRates = 'demo-table-info-cell-up'	
					else if(c.returnRates<_obj.returnRates)c.cellClassName.returnRates = 'demo-table-info-cell-down'
					
					if(c.klWin>_obj.klWin)c.cellClassName.klWin = 'demo-table-info-cell-up'	
					else if(c.klWin<_obj.klWin)c.cellClassName.klWin = 'demo-table-info-cell-down'
					if(c.klDraw>_obj.klDraw)c.cellClassName.klDraw = 'demo-table-info-cell-up'	
					else if(c.klDraw<_obj.klDraw)c.cellClassName.klDraw = 'demo-table-info-cell-down'
					if(c.klLose>_obj.klLose)c.cellClassName.klLose = 'demo-table-info-cell-up'	
					else if(c.klLose<_obj.klLose)c.cellClassName.klLose = 'demo-table-info-cell-down'
					
					_obj = c
        }
      })
//			self.tableData[0].cellClassName= {
//                          klWin: 'demo-table-info-cell-up',
//                          klLose: 'demo-table-info-cell-down'
//                      }
		},
		rowClassName (row, index) {
        if (row.rateSeq === 0) {
            return 'demo-table-info-row';
        }
        return '';
    }
	}
}
</script>

<style lang="less">
	.ivu-table .demo-table-info-row td{
        background-color: #87CEFA;
    }
    .ivu-table .demo-table-info-cell-up {
        color: #ff0000;
    }
    .ivu-table .demo-table-info-cell-down {
        color: 	#32CD32;
    }
</style>
