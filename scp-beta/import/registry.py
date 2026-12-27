"""Run from scp-beta with javap -p mod_SCP dump and integration log."""
import re,sys
from pathlib import Path
src,log=[Path(p).read_text() for p in sys.argv[1:]]
catalog={int(k):v for k,v in re.findall(r'^SCP slot \d+ (\d+) (.+)$',log,re.M)}
assert len(catalog)==253
rooms=re.findall(r'^@ (\S+)',Path('out/scpb/rooms.txt').read_text(),re.M)
blocks=iter(map(int,'204 191 192 221 194 211 225 193 224 224 200 201 202 203 252 205 254 206 217 216 253 226 229 222 214 230 250 223 223 219 209 251 196 213 212 239 8670 245 244 246 247 215 248 249 227 207 208 228 228 210 220 195 232 233 234 235 231 236 237 238 218 240 241 242 243'.split()))
items=iter(map(int,'8620 8621 8622 8623 211 225 8607 8624 8625 8626 8627 8608 8649 8650 8651 193 8642 8652 8274 8275 8276 8277 8600 8660 8659 8606 8601 8609 8646 8648 8645 8647 8643 250 8641 8605 8653 8602 251 8603 8670 8662 8654 8664 8665 8604 8655 8657 8658 8656 8666 8667 8668 8669 8671'.split()))
cups=iter(map(int,'8661 8701 8702 8703 8709 8705 8706 8704 8708 8707 8633 8712 8710 8711 8631 8713 8714 8632 8715 8634 8635 8716 8717 8718 8719 8700'.split()))
docs=dict(zip('500 063 1025 109 000J 50AEJ 420J 458 217 912'.split(),[*range(8610,8619),8663]))
print('# Сверка SCPCraft с вкладкой SCP в Beta 0.18\n')
print('В архиве найдено 65 полей блоков и 180 полей предметов mod_SCP. Таблица сопоставляет их с фактическим списком в игре. Совпадение по назначению не гарантирует одинаковое поведение. Течения и стадии роста используют общий ID. SCPItems соответствует заметкам 8671–8680.\n')
used=set()
for kind,title,n in [('amq','Блоки',65),('up','Предметы',180)]:
    names=re.findall(r'^  public static final '+kind+r' (\w+);',src,re.M)
    assert len(names)==n,len(names)
    print('## '+title+'\n\n| Поле оригинала | ID Beta | Название |\n|---|---:|---|')
    for name in names:
        if kind=='amq': k=next(blocks)
        elif name.startswith('Cup'): k=next(cups)
        elif name.startswith('Pearl'): k=8500+rooms.index(name[5:])
        elif name.endswith('S'):
            code=name[3:-1]
            k=docs[code] if code in docs else 8400+rooms.index(code)
        else:k=next(items)
        used.add(k)
        print(f'| {name} | {k} | {catalog[k]} |')
    print()
assert not any([*blocks,*items,*cups])
print('## Дополнительные позиции и варианты Beta\n')
for k in sorted(catalog.keys()-used):print(f'* {k} {catalog[k]}')
