export const LIGHT_CHART_COLORS = {
  textColor: 'rgba(0, 0, 0, 0.9)',
  placeholderColor: 'rgba(0, 0, 0, 0.35)',
  borderColor: '#CBD1C5',
  containerColor: '#FFFDF8'
}

export const DARK_CHART_COLORS = {
  textColor: 'rgba(255, 255, 255, 0.9)',
  placeholderColor: 'rgba(255, 255, 255, 0.35)',
  borderColor: '#5e5e5e',
  containerColor: '#242424'
}

// /** 图表颜色 */
export function getChartListColor(){
  // 银发之家设计系统色板（VibeFather 养老社区模板 DESIGN 规范）
  const res = [
    '#DEE7D9', // 鼠尾草浅绿
    '#183C34', // 常青深绿
    '#52665D', // 柔松绿
    '#E6B65C', // 暖蜜黄
    '#984B34', // 陶土红
    '#7E9B8A', // 中间绿
    '#B98F4E', // 深蜜
    '#A8BBAF'  // 浅松
  ]
  return res
}

// /**
//  * 更改图表主题颜色
//  *
//  * @export
//  * @param {Array<string>} chartsList
//  * @param {string} theme
//  */
export function changeChartsTheme(chartsList){
  if (chartsList && chartsList.length) {
    const chartChangeColor = getChartListColor()

    for (let index = 0; index < chartsList.length; index++) {
      const elementChart = chartsList[index]

      if (elementChart) {
        const optionVal = elementChart.getOption()

        // 更改主题颜色
        optionVal.color = chartChangeColor

        elementChart.setOption(optionVal, true)
      }
    }
  }
}
