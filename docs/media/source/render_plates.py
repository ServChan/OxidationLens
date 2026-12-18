from pathlib import Path
from tempfile import TemporaryDirectory
from PIL import Image,ImageDraw,ImageFont
import argparse,json,subprocess

ROOT=Path(__file__).resolve().parents[3]
MEDIA=ROOT/'docs/media'
CLI=Path(r'C:\Program Files\PhotoCraft\photocraft-cli.exe')
W,H=1440,704
PLATES=('01-copper-stages','02-neighbor-effect')
FONT=Path('C:/Windows/Fonts')
def host(cmd):
    task=subprocess.run([str(CLI),*map(str,cmd)],capture_output=True)
    if task.returncode: raise RuntimeError(task.stderr.decode('utf-8','replace'))
def create():
    im=Image.new('RGBA',(W,H))
    return im,ImageDraw.Draw(im)
def line(d,path,c,w=2): d.line(path,fill=c,width=w)
def text(d,x,y,s,n,color='#F2EFE9',style='regular'):
    faces={'regular':'segoeui.ttf','bold':'segoeuib.ttf','mono':'consola.ttf'}
    d.text((x,y),s,fill=color,font=ImageFont.truetype(str(FONT/faces[style]),n))
def cube(d,x,y,n,kind):
    (hi,med,low,dark,bright)=kind
    p=[(x,y),(x+n,y-n//2),(x+2*n,y),(x+n,y+n//2)]
    left=[p[0],p[3],(x+n,y+n+n//2),(x,y+n)]
    right=[p[3],p[2],(x+2*n,y+n),(x+n,y+n+n//2)]
    for pts,c in [(left,med),(right,low),(p,hi)]: d.polygon(pts,fill=c)
    line(d,p+[p[0]],bright,3)
    line(d,left[1:]+[left[0]],dark,2);line(d,right[1:]+[right[0]],dark,2)
    for i,j,w in [(3,2,2),(6,3,3),(8,6,3),(3,7,2),(5,8,4)]:
        px=x+i*n//11; py=y+j*n//10+i*n//19
        d.polygon([(px,py),(px+w*n//11,py+w*n//22),(px+w*n//11,py+w*n//22+n//9),(px,py+n//9)],fill=dark if i%2 else bright)
    for i,j in [(3,3),(6,6),(7,3),(9,1)]:
        px=x+n+i*n//11; py=y+n//2+j*n//10-i*n//21
        d.polygon([(px,py),(px+n//5,py-n//10),(px+n//5,py+n//25),(px,py+n//6)],fill=dark)
PHASES=(
 ('#DE936E','#B06D57','#884B3F','#723A33','#F7BE92'),
 ('#C29374','#A27965','#715D53','#57463F','#E4B49A'),
 ('#8CB9A1','#679281','#4C6964','#34504E','#B4CCC2'),
 ('#77C3AC','#539484','#3A6B62','#2C534C','#A9CFBB'),
)
def draw(n):
    stock,b=create(); picture,p=create(); letters,t=create()
    b.rectangle((0,0,W,H),fill='#111114')
    b.rectangle((0,0,7,H-1),fill='#F2EFE9')
    line(b,[(53,99),(1387,99)],'#52525E');line(b,[(53,627),(1387,627)],'#52525E')
    text(t,53,35,'LTS  /  OXIDATION LENS',26,style='bold')
    text(t,1167,38,f'COPPER  /  0{n}',24,style='mono')
    text(t,53,650,'MINECRAFT  /  26.3                                        FABRIC  /  CLIENT',20,'#BBB8C0','mono')
    text(t,1273,650,f'0{n} / 02',20,'#BBB8C0','mono')
    if n==1:
        text(t,53,139,'01  /  СТАДИИ МЕДИ',24,'#BFBBC2','mono')
        text(t,46,206,'Медь под',76,style='bold');text(t,46,292,'лупой',76,style='bold')
        text(t,53,438,'Номер, название стадии',33);text(t,53,494,'и наличие воска.',29,'#B9B6BF')
        for i,(kind,cap) in enumerate(zip(PHASES,('СВЕЖАЯ','ПОТЕМНЕЛА','ИЗЪЕДЕНА','ОКИСЛЕНА'))):
            x=605+i*196;y=310
            cube(p,x,y,66,kind)
            text(t,x,462,f'0{i+1} / 04',23,style='mono')
            text(t,x,502,cap,20,'#C2BFC8','mono')
        p.rectangle((932,185,1140,570),outline='#879A94',width=1)
        text(t,946,195,'ПОД ПРИЦЕЛОМ',20,'#D0DAD6','mono')
        p.rectangle((936,198,939,219),fill='#A5C6B7')
    else:
        text(t,53,139,'02  /  ПРОГНОЗ',24,'#BFBBC2','mono')
        text(t,46,210,'Соседи',76,style='bold');text(t,46,300,'меняют темп',68,style='bold')
        text(t,53,447,'Если рядом медь моложе,',32)
        text(t,53,498,'старение останавливается.',28,'#BCB9C2')
        for j in range(3):
            c='#33313B'; y=236+102*j
            line(p,[(710,y),(991,y+129),(1329,y-25)],c)
            line(p,[(710,y+136),(1050,y-17),(1329,y+111)],c)
        cube(p,905,265,106,PHASES[2]);cube(p,1145,418,84,PHASES[0])
        line(p,[(1160,465),(1114,445),(1101,441)],'#E8B356',4)
        line(p,[(1110,432),(1101,441),(1107,454)],'#E8B356',4)
        text(t,767,166,'3/4  /  ЦЕЛЬ',24,'#D3E3DC','mono')
        text(t,1119,566,'1/4  /  СОСЕД',24,'#E9B695','mono')
        text(t,752,537,'ПРОГНОЗ\nЗАБЛОКИРОВАН',24,'#E8B356','mono')
    return [('Registration and dark stock',stock),('Copper specimen and annotations',picture),('Editorial type',letters)]
def plate(n,slug):
    final=MEDIA/f'{slug}.png'; project=MEDIA/'source'/f'{slug}.pcraft'
    with TemporaryDirectory() as temp:
        tmp=Path(temp)
        args=['run','--new',json.dumps(dict(width=W,height=H,mode='rgb',depth=8,background='transparent',name=slug,resolution=72,profile='srgb'))]
        for i,(name,layer) in enumerate(draw(n)):
            a=tmp/f'{i}.png';layer.save(a)
            args.extend(['--cmd','file.placeEmbedded','--params',json.dumps(dict(path=str(a),fit=False,smartObject=False,center=[W//2,H//2])),'--cmd','layer.renameLayer','--params',json.dumps(dict(name=name))])
        host(args+['--no-gpu','--out',project])
    host(['run',project,'--no-gpu','--metadata','scrub','--out',final])
def check(slug):
    final=MEDIA/f'{slug}.png'; project=MEDIA/'source'/f'{slug}.pcraft'
    with TemporaryDirectory() as temp:
        f=Path(temp)/(slug+'.png')
        host(['run',project,'--no-gpu','--metadata','scrub','--out',f])
        if f.read_bytes()!=final.read_bytes(): raise ValueError(f'Export mismatch: {slug}')
        print(f'{slug}: identical PNG')
if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('mode',choices=('regenerate','verify'))
    opt=parser.parse_args()
    for i,slug in enumerate(PLATES,1):
        if opt.mode=='regenerate': plate(i,slug)
        else: check(slug)
