(function($, owner) {
	var baseUri = "http://192.168.50.53:9891/rest/";
	var baseoption = {
		legend: {
			data: ['胜支持', '平支持','负支持']
		},
		grid: {
			x: 35,
			x2: 10,
			y: 30,
			y2: 25
		},
		tooltip: {
			show: true
		},
		calculable: false,
		xAxis: [{
			type: 'category',
			data: []
		}],
		yAxis: [{
			type: 'value',
			splitArea: {
				show: true
			}
		}],
		series: [{
			name: '胜支持',
			type: 'line',
			itemStyle : {  
	            normal : {  
	                color:'red',  //圈圈的颜色
	                lineStyle:{  
	                    color:'red'  //线的颜色
	                }  
	            }  
	        },  
			data: []
		}, {
			name: '平支持',
			type: 'line',
			itemStyle : {  
	            normal : {  
	                color:'green',  //圈圈的颜色
	                lineStyle:{  
	                    color:'green'  //线的颜色
	                }  
	            }  
	        }, 
			data: []
		}, {
			name: '负支持',
			type: 'line',
			itemStyle : {  
	            normal : {  
	                color:'blue',  //圈圈的颜色
	                lineStyle:{  
	                    color:'blue'  //线的颜色
	                }  
	            }  
	        },
			data: []
		}]
	};
	
	owner.matchs = function(dom, datestr, callback) {
		callback = callback || $.noop;
		datestr = datestr.replace(/-/g,'');
		mui.ajax(baseUri+'app/matchs?matchIdx='+datestr,{
			data:{
			},
			dataType:'json',//服务器返回json格式数据
			type:'get',//HTTP请求类型
			timeout:30000,//超时时间设置为10秒；
			headers:{'Content-Type':'application/json'},	              
			success:function(data){
				dom.innerHTML = "";
				var res = data;
				if(res.code != 0){
					return callback(res.message);
				}
				var datas = res.data;
				if(datas.length == 0){
					var span = document.createElement("span");
					span.innerHTML = "暂无数据";
					dom.appendChild(span);
				}else{
					for(var i=0; i<datas.length; i++){
						var da = datas[i];
						var div = document.createElement("div");
						var htm ='<div class="mui-row text-center">'
						+'<span>'+da.match_team+'</span><span style="color: red;">'+(da.match_result || "")+'</span>'
						+'</div>'
						+'<div class="mui-row text-center pad10">'
						+'<table border="1" bordercolor="#66a3d2" width="100%">'
						+'<tr>'
						+'<td rowspan="3"><span>'+da.match_idx+'</span><br><span class="matchType">'+da.match_type+'</span><br><span>'+da.match_time.split(" ")[1]+'</span></td>'
						+'<td></td>'
						+'<td>胜</td>'
						+'<td>平</td>'
						+'<td>负</td>'
						+'<td rowspan="3" style="color: #ffbf00;touch-action: none;" class="jpfenxi" code="'+da.match_code+'">分析</td>'
						+'</tr>'
						+'<tr>'
						+'<td>0</td>'
						+'<td>'+(da.ouzhi_win || "")+'</td>'
						+'<td>'+(da.ouzhi_draw || "")+'</td>'
						+'<td>'+(da.ouzhi_lose || "")+'</td>'
						+'</tr>'
						+'<tr>';
						
						if(da.rq_num > 0)
							htm += '<td style="color:green">'+(da.rq_num || '-')+'</td>';
						else
							htm += '<td style="color:red">'+(da.rq_num || '-')+'</td>';
						htm += '<td>'+(da.rq_win || '-')+'</td>'
						+'<td>'+(da.rq_draw || '-')+'</td>'
						+'<td>'+(da.rq_lose || '-')+'</td>'
						+'</tr>'
						+'</table>'
						+'</div>'
						+'<hr/>';
						div.innerHTML = htm;
						dom.appendChild(div);
					}
				}
				return callback('');
			},
			error:function(xhr,type,errorThrown){
				//异常处理；
				console.log(type,errorThrown)
				return callback('网络异常');
			}
		});
	};


	owner.fillcharts_per = function(matchcode, callback) {
		callback = callback || $.noop;
		mui.ajax(baseUri+'queryResultByCode?matchCode='+matchcode,{
			data:{
			},
			dataType:'json',//服务器返回json格式数据
			type:'get',//HTTP请求类型
			timeout:30000,//超时时间设置为10秒；
			headers:{'Content-Type':'application/json'},	              
			success:function(data){
				var res = data;
				if(res.code != 0){
					return callback(res.message);
				}
				var datas = res.data;
				var optionAll = cloneObj(baseoption);
				var option40 = cloneObj(baseoption);
				var optionRq = cloneObj(baseoption);
				var optionRqgs = cloneObj(baseoption);
				
				if(datas.length == 0){
					return callback('暂无数据');
				}else{
					for(var i=0; i<datas.length; i++){
						var c = datas[i];
						var d = new Date(c.createDate);
						c.createDate = (d.getHours()) + ":" + (d.getMinutes())
						optionAll.xAxis[0].data.push(c.createDate)
						optionAll.series[0].data.push(c.zztjzbWin)
						optionAll.series[1].data.push(c.zztjzbDraw)
						optionAll.series[2].data.push(c.zztjzbLose)
						optionAll.yAxis[0].max=Math.ceil(c.zztjzbWin>c.zztjzbDraw?(c.zztjzbWin>c.zztjzbLose?c.zztjzbWin:c.zztjzbLose):(c.zztjzbDraw>c.zztjzbLose?c.zztjzbDraw:c.zztjzbLose))+10
			      
			      		option40.xAxis[0].data.push(c.createDate)
						option40.series[0].data.push(c.zztj40Win)
						option40.series[1].data.push(c.zztj40Draw)
						option40.series[2].data.push(c.zztj40Lose)
						option40.yAxis[0].max=Math.ceil(c.zztj40Win>c.zztj40Draw?(c.zztj40Win>c.zztj40Lose?c.zztj40Win:c.zztj40Lose):(c.zztj40Draw>c.zztj40Lose?c.zztj40Draw:c.zztj40Lose))+10
			      
			      		$('#rq')[0].innerText='('+c.rqNum+')'
			      		optionRq.xAxis[0].data.push(c.createDate)
						optionRq.series[0].data.push(c.rqzztjzbWin)
						optionRq.series[1].data.push(c.rqzztjzbDraw)
						optionRq.series[2].data.push(c.rqzztjzbLose)
						optionRq.yAxis[0].max=Math.ceil(c.rqzztjzbWin>c.rqzztjzbDraw?(c.rqzztjzbWin>c.rqzztjzbLose?c.rqzztjzbWin:c.rqzztjzbLose):(c.rqzztjzbDraw>c.rqzztjzbLose?c.rqzztjzbDraw:c.rqzztjzbLose))+10
			      
			      		optionRqgs.xAxis[0].data.push(c.createDate)
						optionRqgs.series[0].data.push(c.zztjzbRqgsWin)
						optionRqgs.series[1].data.push(c.zztjzbRqgsDraw)
						optionRqgs.series[2].data.push(c.zztjzbRqgsLose)
						optionRqgs.yAxis[0].max=Math.ceil(c.zztjzbRqgsWin>c.zztjzbRqgsDraw?(c.zztjzbRqgsWin>c.zztjzbRqgsLose?c.zztjzbRqgsWin:c.zztjzbRqgsLose):(c.zztjzbRqgsDraw>c.zztjzbRqgsLose?c.zztjzbRqgsDraw:c.zztjzbRqgsLose))+10
			      
					}
					var lineChart = echarts.init($('#lineChart1')[0]);
					lineChart.setOption(optionAll);
					lineChart = echarts.init($('#lineChart2')[0]);
					lineChart.setOption(option40);
					lineChart = echarts.init($('#lineChart3')[0]);
					lineChart.setOption(optionRq);
					lineChart = echarts.init($('#lineChart4')[0]);
					lineChart.setOption(optionRqgs);
				}
				return callback('');
			},
			error:function(xhr,type,errorThrown){
				//异常处理；
				console.log(type,errorThrown)
				return callback('网络异常');
			}
		});
	};
	
	owner.fillcharts_lisan = function(matchcode, callback) {
		callback = callback || $.noop;
		mui.ajax(baseUri+'queryLisanByCode?matchCode='+matchcode,{
			data:{
			},
			dataType:'json',//服务器返回json格式数据
			type:'get',//HTTP请求类型
			timeout:30000,//超时时间设置为10秒；
			headers:{'Content-Type':'application/json'},	              
			success:function(data){
				var res = data;
				if(res.code != 0){
					return callback(res.message);
				}
				var datas = res.data;
				var option1 = cloneObj(baseoption);
				var option2 = cloneObj(baseoption);
				if(datas.length == 0){
					return callback('暂无数据');
				}else{
					for(var i=0; i<datas.length; i++){
						var c = datas[i];
						var d = new Date(c.createDate);
						c.createDate = (d.getHours()) + ":" + (d.getMinutes())
						option1.xAxis[0].data.push(c.createDate)
						option1.series[0].data.push(c.tjWin)
						option1.series[1].data.push(c.tjDraw)
						option1.series[2].data.push(c.tjLose)
						option1.yAxis[0].max=Math.ceil(c.tjWin>c.tjDraw?(c.tjWin>c.tjLose?c.tjWin:c.tjLose):(c.tjDraw>c.tjLose?c.tjDraw:c.tjLose))+10
	
						option2.xAxis[0].data.push(c.createDate)
						option2.series[0].data.push(c.lszWin)
						option2.series[1].data.push(c.lszDraw)
						option2.series[2].data.push(c.lszLose)
						option2.yAxis[0].max=Math.ceil(c.lszWin>c.lszDraw?(c.lszWin>c.lszLose?c.lszWin:c.lszLose):(c.lszDraw>c.lszLose?c.lszDraw:c.lszLose))+1

					}
					var lineChart = echarts.init($('#lineChart5')[0]);
					lineChart.setOption(option1);
					lineChart = echarts.init($('#lineChart6')[0]);
					lineChart.setOption(option2);
				}
				return callback('');
			},
			error:function(xhr,type,errorThrown){
				//异常处理；
				console.log(type,errorThrown)
				return callback('网络异常');
			}
		});
	};
	
	var cloneObj = function(obj){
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
	};
}(mui, window.logic = {}));