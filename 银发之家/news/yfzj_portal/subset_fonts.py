#!/usr/bin/env python
"""扫描站点全部中文用字，把本机 Noto Serif/Sans SC 可变字体子集化为 woff2 自托管。
仅保留站点实际用到的字符，产物体积很小；不使用任何字体 CDN。"""
import os
import re
import sys

from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, 'src')
OUT = os.path.join(ROOT, 'src', 'assets', 'fonts')

FONTS = [
    (r'C:\Windows\Fonts\NotoSerifSC-VF.ttf', 'noto-serif-sc-subset.woff2'),
    (r'C:\Windows\Fonts\NotoSansSC-VF.ttf', 'noto-sans-sc-subset.woff2'),
]

# 额外兜底字符：常用标点、数字、拉丁字母与常见界面用字
EXTRA = (
    '0123456789'
    'abcdefghijklmnopqrstuvwxyz'
    'ABCDEFGHIJKLMNOPQRSTUVWXYZ'
    ' ，。、；：？！「」『』（）《》—…·％￥°×／-'
    'abcdefghijklmnopqrstuvwxyz.,:;?!()[]/\\@#&*+=<>~"\'’“”'
    '标准大字全部活动餐饮空间早餐午餐晚餐素食包含可选开放安全门禁'
    '姓名电子邮箱联系电话期望日期时段问题保存预约重新填写'
    '一二三四五六七八九十上下中午傍晚年月日周前后第张共'
    '本人父母伴侣其他亲友暂不确定独立生活协助记忆照护'
    '展开收起关闭图片查看左右滑动对比功能区清单建筑面积每月起'
    '已切换为模式页面导航到访安排联系方式参观时间建议时长社区地址咨询电话'
    '请先补全以下信息填写有效的地址选择今天或之后的日期一个期望时段您的姓名'
    '本设备暂时无法保存本地记录以下为您本次填写的内容摘要并未发送任何消息'
    '您选择的时间为如需要联系示例社区请致电平方米米元'
)


def collect_chars():
    chars = set(EXTRA)
    for base in (SRC,):
        for dirpath, _dirs, files in os.walk(base):
            for fn in files:
                if fn.endswith(('.ts', '.tsx', '.css')):
                    with open(os.path.join(dirpath, fn), encoding='utf-8') as fh:
                        chars.update(fh.read())
    idx = os.path.join(ROOT, 'index.html')
    if os.path.exists(idx):
        with open(idx, encoding='utf-8') as fh:
            chars.update(fh.read())
    # 仅保留需要 CJK 字体承载的字符（含中文标点），拉丁交给 Fraunces / Atkinson
    keep = set()
    for ch in chars:
        cp = ord(ch)
        if cp < 0x20:
            continue
        if 0x2E80 <= cp <= 0x9FFF or 0xF900 <= cp <= 0xFAFF or 0xFF00 <= cp <= 0xFFEF or 0x3000 <= cp <= 0x303F:
            keep.add(ch)
    return keep


def main():
    chars = collect_chars()
    text = ''.join(sorted(chars))
    os.makedirs(OUT, exist_ok=True)
    print('CJK glyphs needed:', len(chars))
    for src, name in FONTS:
        if not os.path.exists(src):
            print('MISSING source font:', src)
            return 1
        font = TTFont(src)
        opts = subset.Options()
        opts.flavor = 'woff2'
        opts.desubroutinize = True
        opts.layout_features = ['*']
        opts.name_IDs = ['*']
        opts.notdef_outline = True
        opts.recalc_bounds = True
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