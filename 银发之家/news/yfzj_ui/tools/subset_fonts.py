#!/usr/bin/env python
"""为管理后台生成中文子集字体（扫描 src 全部中文用字），自托管、不使用字体 CDN。"""
import os
import sys

from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'src')
OUT = os.path.join(ROOT, 'src', 'assets', 'fonts')

FONTS = [
    (r'C:\Windows\Fonts\NotoSerifSC-VF.ttf', 'noto-serif-sc-subset.woff2'),
    (r'C:\Windows\Fonts\NotoSansSC-VF.ttf', 'noto-sans-sc-subset.woff2'),
]

EXTRA = (
    '0123456789'
    ' ，。、；：？！「」『』（）《》—…·％￥°×／-'
    '银发之家银发智询小智知识库照护方案日常生活社区餐饮居住户型常见问题预约参观'
    '标准大字登录退出账号密码验证码记住首页系统管理监控工具用户角色菜单部门岗位'
    '字典参数通知公告日志在线任务数据服务表单构建代码生成接口文档连接池监视'
    '来访管理入退在住智能监测设备告警规则详情项目护理等级计划老人排班房型楼层床位'
    '健康评估入住退住押金费用结算查询新增修改删除导出刷新搜索重置提交取消确定'
    '姓名性别年龄电话身份证地址状态备注创建时间更新操作序号共条页前往'
    '张阿姨李伯伯王奶奶赵大伯未找到相关数据知识库中未找到相关内容建议联系管理员'
    '上午下午中午傍晚年月日时分秒周今天明天昨天全部已启用停用正常异常'
    '一二三四五六七八九十百千万亿元㎡平方米米元每月起包含可选开放安全门禁'
    '本人父母伴侣其他亲友暂不确定独立生活协助记忆照护参考资料片段点击展开原文'
    '新增对话发送请输入您的问题会话历史删除对话正在思考回答完成'
)


def collect():
    chars = set(EXTRA)
    for dirpath, dirs, files in os.walk(SRC):
        dirs[:] = [d for d in dirs if d not in ('node_modules', 'fonts')]
        for fn in files:
            if fn.endswith(('.vue', '.js', '.ts', '.json', '.scss')):
                try:
                    with open(os.path.join(dirpath, fn), encoding='utf-8') as fh:
                        chars.update(fh.read())
                except Exception:
                    pass
    keep = set()
    for ch in chars:
        cp = ord(ch)
        if 0x2E80 <= cp <= 0x9FFF or 0xF900 <= cp <= 0xFAFF or 0xFF00 <= cp <= 0xFFEF or 0x3000 <= cp <= 0x303F:
            keep.add(ch)
    return keep


def main():
    chars = collect()
    text = ''.join(sorted(chars))
    os.makedirs(OUT, exist_ok=True)
    print('CJK glyphs needed:', len(chars))
    for src, name in FONTS:
        if not os.path.exists(src):
            print('MISSING', src)
            return 1
        font = TTFont(src)
        opts = subset.Options()
        opts.flavor = 'woff2'
        opts.desubroutinize = True
        opts.layout_features = ['*']
        opts.name_IDs = ['*']
        opts.notdef_outline = True
        opts.drop_tables += ['DSIG']
        sub = subset.Subsetter(options=opts)
        sub.populate(text=text)
        sub.subset(font)
        font.flavor = 'woff2'
        dest = os.path.join(OUT, name)
        font.save(dest)
        font.close()
        print(f'{name}: {os.path.getsize(dest) / 1024:.1f} KB')
    return 0


if __name__ == '__main__':
    sys.exit(main())