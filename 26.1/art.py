"""Desenha as texturas da saturação e do aviso de invisibilidade."""
from PIL import Image
from pathlib import Path
A=Path(__file__).parent/'src/main/resources/assets/shadowmenu'
F=A/'textures/gui/sprites/hud/food'
for f in F.glob('*_empty.png'):
    im=Image.open(f).convert('RGBA'); w,h=im.size; o=Image.new('RGBA',(w,h))
    solid=lambda x,y:0<=x<w and 0<=y<h and im.getpixel((x,y))[3]>0
    for y in range(h):
        for x in range(w):
            if solid(x,y) and not all(solid(x+a,y+b) for a,b in((1,0),(-1,0),(0,1),(0,-1))): o.putpixel((x,y),(255,255,255,255))
    o.save(F/f.name.replace('_empty','_saturation')); print(f.name,(w,h))
# A coxa do jogo tem outra forma: mesma ideia, com o contorno dela.
SH="..##..... .####.... ######... #######.. .######.. ..#####.. ...###### ......### ......##.".split()
o=Image.new('RGBA',(9,9)); solid=lambda x,y:0<=x<9 and 0<=y<9 and SH[y][x]=='#'
for y in range(9):
    for x in range(9):
        if solid(x,y) and not all(solid(x+a,y+b) for a,b in((1,0),(-1,0),(0,1),(0,-1))): o.putpixel((x,y),(255,)*4)
o.save(F/'original_saturation.png')
W="""
.......##.......
......#yy#......
......#yy#......
.....#yyyy#.....
.....#y##y#.....
....#yy##yy#....
....#yy##yy#....
...#yyy##yyy#...
...#yyy##yyy#...
..#yyyy##yyyy#..
..#yyyyyyyyyy#..
.#yyyyy##yyyyy#.
.#yyyyy##yyyyy#.
#yyyyyyyyyyyyyy#
#oooooooooooooo#
.##############.
""".split()
im=Image.new('RGBA',(16,16))
for y,l in enumerate(W):
    for x,c in enumerate(l): im.putpixel((x,y),{'.':(0,0,0,0),'#':(26,20,10,255),'y':(255,205,40,255),'o':(232,150,20,255)}[c])
(A/'textures/particle').mkdir(exist_ok=True); im.save(A/'textures/particle/invisible.png')
