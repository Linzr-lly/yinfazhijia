/**
 * 全站文案与资源集中配置。
 * 更换品牌 / 地点 / 受众 / 电话时只需修改本文件，无需改动组件。
 */

export const brand = {
  name: '银发之家',
  location: '中国·杭州',
  communityType: '全服务养老生活社区',
  audience: '长辈及其家人',
  phone: '0571-8888-6100',
  phoneHref: 'tel:057188886100',
  address: '杭州市西湖区留下街道·青溪路 18 号',
  visitingHours: '周一至周六 上午 9:00 – 下午 5:00',
}

export const nav = [
  { id: 'care', label: '照护方案' },
  { id: 'daily-life', label: '日常生活' },
  { id: 'dining', label: '社区餐饮' },
  { id: 'residences', label: '居住户型' },
  { id: 'faq', label: '常见问题' },
]

export const hero = {
  eyebrow: `${brand.communityType} · ${brand.location}`,
  title: '熟悉的节奏，恰到好处的守护。',
  titleLines: ['熟悉的节奏，', '恰到好处的守护。'],
  lede: `${brand.name} 以周到照护、可口三餐与顺应个人志趣的日常安排，欢迎${brand.audience}在此安居。`,
  primaryCta: '了解照护方案',
  secondaryCta: '预约参观',
  phoneLine: `有疑问？致电 ${brand.phone}`,
  image: './images/hero-courtyard.webp',
  imageAlt: '温馨居住社区的遮荫花园连廊与庭院',
  caption: '一方为从容清晨而设的庭院。',
}

export const assurances = [
  {
    icon: 'utensils',
    title: '每日现制三餐',
    body: '每餐均提供多款风味选择。',
  },
  {
    icon: 'sparkles',
    title: '每周保洁与床品更换',
    body: '让居家起居轻松省心。',
  },
  {
    icon: 'clock',
    title: '全天候在岗照护团队',
    body: '当需求变化时，熟悉的面孔随时响应。',
  },
] as const

export const welcome = {
  eyebrow: '从您的日常出发，而非一纸清单',
  title: '家，依然该有您自己的模样。',
  body: `留住您钟爱的生活习惯，把繁琐杂务放心交给我们。在${brand.name}，私密公寓、邻里共餐与熟悉的一周节律，都能与恰如其分的协助自然共存。`,
  guides: [
    '想卸下买菜做饭与房屋维修的琐事？不妨从独立生活看起。',
    '如果在穿衣、用药提醒或日常行动上多一份照应会更轻松？欢迎了解协助生活。',
    '若记忆力变化让熟悉的生活节律变得吃力？不妨认识我们的记忆照护小院。',
  ],
  note: '参观前不必急着做决定。一次到访只是用来安心发问，而非仓促承诺。',
}

export type CareLevel = {
  key: string
  tab: string
  heading: string
  body: string
  fitFor: string
}

export const care = {
  eyebrow: '因人而异的贴心照护',
  title: '并排对比，看清每一份支持。',
  intro: '以下说明仅供初步参考，真正的照护计划应由长辈本人与家人共同商议制定。',
  levels: [
    {
      key: 'independent',
      tab: '独立生活',
      heading: '按自己的步调生活，少一份家务牵绊。',
      body: '提供私密公寓、每日餐饮、文娱活动、保洁与设施维护，适合希望融入温暖邻里、又不想操心房屋琐事的长辈。',
      fitFor: '生活起居自主，希望享有灵活社交与餐饮服务。',
    },
    {
      key: 'assisted',
      tab: '协助生活',
      heading: '日常起居，始终有稳妥帮手相伴。',
      body: '在同等的居家舒适之上，按需提供穿衣、洗浴、助行与用药提醒等个性化协助。',
      fitFor: '希望继续自主安排日常，同时身边随时有稳定照护支持。',
    },
    {
      key: 'memory',
      tab: '记忆照护',
      heading: '熟悉的线索，安心守护的环境。',
      body: '更小巧亲切的居住组团、稳定规律的作息节律，以及专为认知障碍长辈设计的有益活动。',
      fitFor: '更适合在安全看护环境与清晰结构化引导中生活的人士。',
    },
  ] as CareLevel[],
  table: {
    scrollHint: '左右滑动对比',
    columns: ['独立生活', '协助生活', '记忆照护'],
    rows: [
      { label: '厨师现制三餐', values: ['包含', '包含', '包含'] },
      { label: '每周保洁', values: ['包含', '包含', '包含'] },
      { label: '个人照护计划', values: ['可选', '包含', '包含'] },
      { label: '用药提醒', values: ['可选', '包含', '包含'] },
      { label: '安全庭院出入', values: ['开放', '开放', '安全门禁'] },
    ],
  },
  cta: '预约沟通您的照护选择',
}

export type GalleryItem = {
  src: string
  alt: string
  caption: string
  category: 'activity' | 'dining' | 'space'
  /** 12 列拼贴网格中的占位 */
  span: string
}

export const dailyLife = {
  eyebrow: '寻常一日，自在丰盈',
  title: '看看一天可以怎样度过。',
  intro: '浏览几幕社区里的日常片段。',
  filters: [
    { key: 'all', label: '全部', count: 5 },
    { key: 'activity', label: '活动', count: 3 },
    { key: 'dining', label: '餐饮', count: 1 },
    { key: 'space', label: '空间', count: 1 },
  ],
  items: [
    {
      src: './images/garden-club.webp',
      alt: '长辈们在阳光露台上一起栽种香草',
      caption: '露台园艺社',
      category: 'activity',
      span: 'gallery-a',
    },
    {
      src: './images/art-workshop.webp',
      alt: '开放画桌旁长辈们正绘制植物图案',
      caption: '开放手作画桌',
      category: 'activity',
      span: 'gallery-b',
    },
    {
      src: './images/dining-room.webp',
      alt: '明亮舒适的餐厅内正供应时令午餐',
      caption: '花园餐厅午膳',
      category: 'dining',
      span: 'gallery-c',
    },
    {
      src: './images/apartment-interior.webp',
      alt: '阳光通透、动线宽敞的单间公寓',
      caption: '容得下心爱旧物的空间',
      category: 'space',
      span: 'gallery-d',
    },
    {
      src: './images/music-social.webp',
      alt: '长辈们围坐聆听不插电音乐茶会',
      caption: '午后原声音乐会',
      category: 'activity',
      span: 'gallery-e',
    },
  ] as GalleryItem[],
  scheduleTitle: `${brand.name} 的参考一日`,
  schedule: [
    { time: '上午 7:30', activity: '晨间舒展' },
    { time: '上午 9:00', activity: '园艺社' },
    { time: '中午 12:00', activity: '午餐' },
    { time: '下午 2:00', activity: '艺术工坊' },
    { time: '下午 4:30', activity: '音乐茶会' },
    { time: '傍晚 6:00', activity: '晚餐' },
  ],
  scheduleNote: '活动安排仅为示例，个人起居节奏始终优先。',
}

export type Dish = { name: string; tag?: string }

export const dining = {
  eyebrow: '餐桌，是相聚的地方',
  title: '带着好胃口来，留下来聊聊天。',
  body: `${brand.name} 的每日膳食兼顾熟悉家常味与时令新菜，餐厅氛围从容，没人需要匆忙起身。`,
  image: './images/dining-room.webp',
  imageAlt: '明亮舒适的餐厅内正供应时令午餐',
  imageCaption: '一处可以慢慢享用的餐位',
  printLabel: '打印示例菜单',
  note: '此为示例菜单，具体食材与膳食禁忌请与餐饮团队逐一确认。',
  meals: [
    {
      key: 'breakfast',
      tab: '早餐',
      dishes: [
        { name: '桂花糖藕粥配慢炖秋梨' },
        { name: '时蔬蛋饼配全麦馒头' },
        { name: '原味豆花配蓝莓与核桃' },
      ] as Dish[],
    },
    {
      key: 'lunch',
      tab: '午餐',
      dishes: [
        { name: '龙井香烤鸡配胡萝卜与土豆泥' },
        { name: '奶油南瓜汤配田园沙拉' },
        { name: '柠檬米饭碗配鹰嘴豆与烤时蔬', tag: '素食' },
      ] as Dish[],
    },
    {
      key: 'dinner',
      tab: '晚餐',
      dishes: [
        { name: '清蒸鲈鱼配姜丝与四季豆' },
        { name: '笋干肉饼配烤红薯与青豆' },
        { name: '野菌烩饭配烤番茄', tag: '素食' },
      ] as Dish[],
    },
  ],
}

export type Residence = {
  key: string
  name: string
  area: string
  price: string
  rooms: { label: string; size?: string }[]
  /** SVG 平面图分区 */
  plan: {
    title: string
    description: string
    zones: {
      x: number
      y: number
      w: number
      h: number
      label: string
      sub?: string
      highlight?: boolean
      marker?: boolean
    }[]
    doors: { x: number; y: number; dir: 'right' | 'left' | 'up' }[]
    fixtures: { kind: 'bath' | 'sink' | 'bed' | 'sofa' | 'counter' | 'closet'; x: number; y: number }[]
  }
}

export const residences = {
  eyebrow: '按自己心意安放的空间',
  title: '挑选契合生活的居住格局。',
  intro:
    '每套示例公寓均配备独立卫浴、无障碍零门槛淋浴、加宽门洞、独立温控系统与紧急呼叫按钮。',
  image: './images/apartment-interior.webp',
  imageAlt: '陈设温馨的单间公寓，配有床铺、扶手椅与宽敞通行走道',
  printLabel: '打印户型图',
  note: '月费为本虚构社区的示例参考价，包含餐饮、保洁、日常活动与水电暖；个人照护费用将另行评估沟通。',
  areaLabel: '建筑面积',
  priceLabel: '每月',
  fromLabel: '起',
  zonesTitle: '功能区清单',
  items: [
    {
      key: 'studio',
      name: '开间公寓',
      area: '39 平方米',
      price: '¥6,800',
      rooms: [
        { label: '起居／卧室', size: '4.6 × 4.0 米' },
        { label: '简易备餐台' },
        { label: '无障碍卫浴' },
        { label: '玄关衣柜' },
      ],
      plan: {
        title: '开间公寓平面图',
        description:
          '一间 4.6 米 × 4.0 米的起居兼卧室，进门左侧为玄关衣柜与简易备餐台，右侧为无障碍卫浴，卧室区靠窗布置床铺与扶手椅。',
        zones: [
          { x: 40, y: 40, w: 210, h: 220, label: '起居／卧室', sub: '4.6 × 4.0 米', highlight: true },
          { x: 250, y: 40, w: 110, h: 100, label: '无障碍卫浴' },
          { x: 250, y: 140, w: 110, h: 60, label: '备餐台' },
          { x: 250, y: 200, w: 110, h: 60, label: '玄关衣柜' },
        ],
        doors: [{ x: 336, y: 260, dir: 'up' }],
        fixtures: [
          { kind: 'bed', x: 60, y: 60 },
          { kind: 'sofa', x: 150, y: 170 },
          { kind: 'bath', x: 262, y: 52 },
          { kind: 'sink', x: 262, y: 152 },
          { kind: 'closet', x: 262, y: 212 },
        ],
      },
    },
    {
      key: 'one-bed',
      name: '一居室',
      area: '56 平方米',
      price: '¥8,600',
      rooms: [
        { label: '卧室', size: '3.7 × 3.7 米' },
        { label: '客厅', size: '4.3 × 3.7 米' },
        { label: '简易备餐台' },
        { label: '无障碍卫浴' },
        { label: '双衣柜' },
      ],
      plan: {
        title: '一居室平面图',
        description:
          '左侧为 4.3 米 × 3.7 米客厅，右侧为 3.7 米 × 3.7 米独立卧室，中间走廊连接无障碍卫浴、简易备餐台与两处衣柜。',
        zones: [
          { x: 40, y: 40, w: 150, h: 220, label: '客厅', sub: '4.3 × 3.7 米', highlight: true },
          { x: 190, y: 40, w: 170, h: 120, label: '卧室', sub: '3.7 × 3.7 米' },
          { x: 190, y: 160, w: 85, h: 100, label: '无障碍卫浴' },
          { x: 275, y: 160, w: 85, h: 50, label: '备餐台' },
          { x: 275, y: 210, w: 85, h: 50, label: '双衣柜' },
        ],
        doors: [
          { x: 190, y: 110, dir: 'left' },
          { x: 190, y: 230, dir: 'left' },
        ],
        fixtures: [
          { kind: 'sofa', x: 60, y: 190 },
          { kind: 'bed', x: 210, y: 56 },
          { kind: 'bath', x: 200, y: 176 },
          { kind: 'sink', x: 286, y: 170 },
          { kind: 'closet', x: 286, y: 222 },
        ],
      },
    },
    {
      key: 'companion',
      name: '双人套间',
      area: '46 平方米',
      price: '¥6,200',
      rooms: [
        { label: '独立卧区 A', size: '3.0 × 3.4 米' },
        { label: '独立卧区 B', size: '3.0 × 3.4 米' },
        { label: '共享会客区' },
        { label: '无障碍卫浴' },
        { label: '双衣柜' },
      ],
      plan: {
        title: '双人套间平面图',
        description:
          '上下两处各 3.0 米 × 3.4 米的独立卧区，中间为共享会客区，右侧集中布置无障碍卫浴与双衣柜，两处卧区各自开门通向会客区。',
        zones: [
          { x: 40, y: 40, w: 150, h: 100, label: '卧区 A', sub: '3.0 × 3.4 米', highlight: true },
          { x: 40, y: 140, w: 150, h: 120, label: '共享会客区' },
          { x: 190, y: 40, w: 170, h: 100, label: '卧区 B', sub: '3.0 × 3.4 米' },
          { x: 190, y: 140, w: 85, h: 120, label: '无障碍卫浴' },
          { x: 275, y: 140, w: 85, h: 120, label: '双衣柜' },
        ],
        doors: [
          { x: 110, y: 140, dir: 'up' },
          { x: 190, y: 210, dir: 'left' },
        ],
        fixtures: [
          { kind: 'bed', x: 56, y: 48 },
          { kind: 'bed', x: 206, y: 48 },
          { kind: 'sofa', x: 56, y: 200 },
          { kind: 'bath', x: 200, y: 156 },
          { kind: 'closet', x: 286, y: 156 },
        ],
      },
    },
  ] as Residence[],
}

export const testimonials = {
  eyebrow: '家人们最在意的细节',
  title: '微小的用心，往往最见真章。',
  quotes: [
    {
      text: '爸爸在参观前就把菜单和户型图都看了一遍，到现场时带着自己想问的问题。那次参观让他真切觉得，这是由他自己做的决定。',
      author: '周女士',
      role: '住户女儿',
    },
    {
      text: '我带上了常坐的读书椅，也延续着每周五去茶馆的老习惯。不同的是，现在再也不用每天操心晚饭吃什么，或者家里哪里要修。',
      author: '陈伯伯',
      role: '协助生活住户',
    },
    {
      text: '照护等级对比表帮我们找到了一种平和的方式来聊「需要帮助」这件事，让整场对话不再充满失去感。',
      author: '林女士与徐先生',
      role: '来访家属',
    },
  ],
  note: '以上姓名与感言均为本演示站点的虚构示例内容。',
}

export const faq = {
  eyebrow: '欢迎随时发问',
  title: '来走走看看前，常见的一些问题。',
  items: [
    {
      q: '我需要提前确定选哪种照护等级吗？',
      a: '不需要。带着您的疑问和日常习惯来聊就好，照护对比表只是开启沟通的起点。',
    },
    {
      q: '住户可以自带家里的家具吗？',
      a: '当然可以。一把心爱的扶手椅、老照片和熟悉的床品能让房间更有家的气息，参观时我们可以一起核对尺寸。',
    },
    {
      q: '月费包含哪些项目？',
      a: '示例月费涵盖居所、每日三餐、每周保洁、文娱活动、设施维护与水电暖；个人照护服务会在评估后单独说明价格。',
    },
    {
      q: '特殊饮食需求如何照顾？',
      a: '每餐均提供多项选择，入住前餐饮团队会逐一确认过敏原、忌口与软烂度等个性化需求。',
    },
    {
      q: '一次参观大概需要多久？',
      a: '建议预留约 45 分钟，用于参观样板居室、公共空间并留出充足答疑时间，欢迎与家人同行。',
    },
    {
      q: '预约参观是否代表一定要入住？',
      a: '完全不是。到访只是实地看看环境、认识工作人员，帮您理清接下来想了解什么。',
    },
  ],
}

export const tour = {
  eyebrow: '轻松到访，不必拘谨',
  title: '以访客身份走进来，带着更清晰的规划离开。',
  body: '挑一个方便的日子和时段，告诉我们同行人数并写下您最关心的问题，无需准备任何材料。',
  submitLabel: '保存参观预约',
  resetLabel: '重新填写预约',
  errorSummaryTitle: '请先补全以下信息：',
  fields: {
    name: { label: '姓名', required: true, autocomplete: 'name', placeholder: '' },
    email: { label: '电子邮箱', required: true, autocomplete: 'email', placeholder: '' },
    phone: { label: '联系电话（选填）', required: false, autocomplete: 'tel', placeholder: '' },
    forWhom: {
      label: '本次参观为谁了解？',
      options: ['本人', '父母', '伴侣', '其他亲友'],
    },
    careType: {
      label: '意向照护类型',
      options: ['暂不确定', '独立生活', '协助生活', '记忆照护'],
    },
    date: { label: '期望日期', required: true },
    slot: { label: '期望时段', required: true },
    notes: { label: '问题或无障碍协助需求（选填）', required: false },
  },
  slots: ['上午 10:00', '下午 1:00', '下午 4:00'],
  errors: {
    name: '请填写您的姓名。',
    email: '请填写有效的电子邮箱地址。',
    date: '请选择期望到访日期。',
    datePast: '请选择今天或之后的日期。',
    slot: '请选择一个期望时段。',
  },
  visitInfo: {
    title: '到访信息',
    rows: [
      { label: '参观时间', value: brand.visitingHours },
      { label: '建议时长', value: '建议预留约 45 分钟' },
      { label: '社区地址', value: brand.address },
      { label: '咨询电话', value: brand.phone },
    ],
  },
  confirmTitle: '您的参观预约已保存在本设备中',
  confirmBody: '并未发送任何消息。',
  confirmTemplate: (date: string, slot: string) =>
    `您选择的时间为「${date}」的「${slot}」。如需联系示例社区，请致电 ${brand.phone}。`,
  storageUnavailable: '本设备暂时无法保存本地记录，以下为您本次填写的内容摘要。',
}

export const footer = {
  tagline: `面向${brand.audience}的${brand.communityType}`,
  linksTitle: '页面导航',
  visitTitle: '到访安排',
  contactTitle: '联系方式',
  links: [...nav, { id: 'tour', label: '预约参观' }],
  visitingLine: `参观时间：${brand.visitingHours}`,
  disclaimer: '页面中的费用、菜单、房态与机构信息均为演示示例内容。',
}

export const a11y = {
  skipLink: '跳至正文内容',
  textSizeLabel: '字号',
  textSizeStandard: '标准',
  textSizeLarge: '大字',
  textSizeAnnounce: (large: boolean) => (large ? '已切换为大字模式' : '已切换为标准字号'),
  menuOpen: '展开导航菜单',
  menuClose: '收起导航菜单',
  lightboxTitle: '图片查看',
  lightboxClose: '关闭图片查看',
  lightboxPrev: '上一张',
  lightboxNext: '下一张',
  lightboxCount: (i: number, total: number) => `第 ${i} 张，共 ${total} 张`,
  galleryFilterLabel: '按类别筛选日常片段',
  careTabsLabel: '照护等级',
  mealTabsLabel: '餐次',
  residenceListLabel: '可选户型',
  faqListLabel: '常见问题',
  expanded: '已展开',
  collapsed: '已收起',
}