(function () {
  var style = getComputedStyle(document.documentElement);
  var accent = style.getPropertyValue('--accent').trim();
  var accent2 = style.getPropertyValue('--accent2').trim();
  var ink = style.getPropertyValue('--ink').trim();
  var muted = style.getPropertyValue('--muted').trim();
  var rule = style.getPropertyValue('--rule').trim();
  var bg2 = style.getPropertyValue('--bg2').trim();

  var fontFamily = "'Instrument Sans', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif";
  var monoFamily = "'Geist Mono', 'SFMono-Regular', Consolas, monospace";

  // ---------- Chart 1: 2025 sales comparison ----------
  var sales = [
    { name: '理想汽车', value: 40.6, type: 'cn' },
    { name: '小米汽车', value: 41.2, type: 'cn' },
    { name: '零跑汽车', value: 59.7, type: 'cn' },
    { name: '长城汽车', value: 132.4, type: 'cn' },
    { name: '特斯拉', value: 163.6, type: 'global' },
    { name: '奇瑞集团', value: 280.6, type: 'cn' },
    { name: '长安汽车', value: 291.3, type: 'cn' },
    { name: '吉利汽车', value: 302.5, type: 'cn' },
    { name: '中国一汽', value: 330, type: 'cn' },
    { name: '上汽集团', value: 450.7, type: 'cn' },
    { name: '比亚迪', value: 454.5, type: 'cn' },
    { name: '大众集团', value: 898, type: 'global' },
    { name: '丰田', value: 1053.7, type: 'global' }
  ];

  var salesEl = document.getElementById('chart-sales');
  if (salesEl) {
    var salesChart = echarts.init(salesEl, null, { renderer: 'svg' });
    salesChart.setOption({
      animation: false,
      textStyle: { fontFamily: fontFamily, color: ink },
      grid: { left: 96, right: 86, top: 18, bottom: 42 },
      tooltip: {
        trigger: 'axis',
        appendToBody: true,
        axisPointer: { type: 'shadow' },
        backgroundColor: ink,
        borderWidth: 0,
        textStyle: { color: bg2, fontFamily: fontFamily, fontSize: 12 },
        formatter: function (params) {
          var p = params[0];
          var row = sales[params[0].dataIndex];
          var tag = row.type === 'global' ? '国外' : '国内';
          return '<b>' + p.name + '</b> · ' + tag + '<br/>2025 销量：<b>' + p.value + ' 万辆</b>';
        }
      },
      xAxis: {
        type: 'value',
        max: 1150,
        axisLabel: {
          color: muted,
          fontFamily: monoFamily,
          fontSize: 10,
          formatter: '{value}'
        },
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: rule, type: 'dashed' } },
        name: '万辆',
        nameTextStyle: { color: muted, fontFamily: monoFamily, fontSize: 10, padding: [0, 0, 0, -20] }
      },
      yAxis: {
        type: 'category',
        data: sales.map(function (d) { return d.name; }),
        axisLabel: {
          color: ink,
          fontFamily: fontFamily,
          fontSize: 12,
          fontWeight: 600
        },
        axisLine: { show: false },
        axisTick: { show: false }
      },
      series: [{
        type: 'bar',
        barWidth: 18,
        data: sales.map(function (d) {
          return {
            value: d.value,
            itemStyle: {
              color: d.type === 'global' ? accent2 : accent,
              borderRadius: [0, 2, 2, 0]
            }
          };
        }),
        label: {
          show: true,
          position: 'right',
          distance: 8,
          color: ink,
          fontFamily: monoFamily,
          fontSize: 11,
          formatter: function (p) {
            return String(p.value);
          }
        },
        emphasis: {
          itemStyle: { opacity: 0.82 }
        }
      }]
    });
    window.addEventListener('resize', function () { salesChart.resize(); });
  }

  // ---------- Chart 2: real-world range derating ----------
  var rangeEl = document.getElementById('chart-range');
  if (rangeEl) {
    var rangeData = [
      { label: 'CLTC 标称', value: 600, note: '实验室理想工况' },
      { label: '春秋实际', value: 540, note: '约 9 折' },
      { label: '夏季开空调', value: 510, note: '约 8.5 折' },
      { label: '高速 120km/h', value: 450, note: '约 7.5 折' },
      { label: '冬季 −10℃', value: 390, note: '约 6.5 折' }
    ];
    var rangeChart = echarts.init(rangeEl, null, { renderer: 'svg' });
    rangeChart.setOption({
      animation: false,
      textStyle: { fontFamily: fontFamily, color: ink },
      grid: { left: 28, right: 28, top: 34, bottom: 30, containLabel: true },
      tooltip: {
        trigger: 'axis',
        appendToBody: true,
        axisPointer: { type: 'shadow' },
        backgroundColor: ink,
        borderWidth: 0,
        textStyle: { color: bg2, fontFamily: fontFamily, fontSize: 12 },
        formatter: function (params) {
          var row = rangeData[params[0].dataIndex];
          return '<b>' + row.label + '</b><br/>可行驶里程：<b>' + row.value + ' km</b><br/>' + row.note;
        }
      },
      xAxis: {
        type: 'category',
        data: rangeData.map(function (d) { return d.label; }),
        axisLabel: { color: ink, fontFamily: fontFamily, fontSize: 11, interval: 0 },
        axisLine: { lineStyle: { color: rule } },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        max: 650,
        axisLabel: { color: muted, fontFamily: monoFamily, fontSize: 10 },
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: rule, type: 'dashed' } }
      },
      series: [{
        type: 'bar',
        barWidth: '44%',
        data: rangeData.map(function (d, i) {
          return {
            value: d.value,
            itemStyle: {
              color: i === rangeData.length - 1 ? accent2 : accent,
              opacity: 1 - i * 0.1,
              borderRadius: [2, 2, 0, 0]
            }
          };
        }),
        label: {
          show: true,
          position: 'top',
          color: ink,
          fontFamily: monoFamily,
          fontSize: 11,
          formatter: '{c} km'
        }
      }]
    });
    window.addEventListener('resize', function () { rangeChart.resize(); });
  }
})();
