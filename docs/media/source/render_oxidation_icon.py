from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageOps
from tile import Sprite

ROOT = Path(__file__).resolve().parents[3]
MEDIA = ROOT / 'docs/media'
ASSET = ROOT / 'src/client/resources/assets/oxidationlens/icon.png'

def mark32():
    s = Sprite(32)
    d = s.draw
    d.polygon([(5,14),(14,9),(24,14),(24,22),(14,26),(5,22)], fill='#A38AC7')
    d.polygon([(5,14),(14,18),(14,26),(5,22)], fill='#80649F')
    d.polygon([(14,18),(24,14),(24,22),(14,26)], fill='#534071')
    d.line([(5,14),(14,18),(24,14)], fill='#E9DFFF')
    d.line([(14,18),(14,26)], fill='#E9DFFF')
    for a,b in [((7,16),(8,18)),((6,19),(10,20)),((9,21),(12,22)),((16,19),(18,21)),((19,18),(20,19))]:
        d.rectangle((a,b), fill='#527B7A')
    d.polygon([(19,5),(22,5),(25,8),(25,12),(23,14),(26,17),(25,19),(22,18),(19,15),
               (16,15),(13,12),(13,8),(16,5)], fill='#E6992D')
    d.polygon([(17,5),(21,5),(24,8),(24,11),(21,14),(17,14),(14,11),(14,8)], fill='#F6C84F')
    d.line([(14,8),(17,5),(20,5)], fill='#FFE995', width=2)
    d.polygon([(18,7),(20,7),(22,9),(22,10),(20,12),(18,12),(16,10),(16,9)], fill='#34244E')
    d.line([(17,9),(19,8)], fill='#80649F')
    d.line([(22,14),(25,17)], fill='#F6C84F', width=2)
    return s.plate()

def mark16():
    s=Sprite(16)
    s.stamp(2,2, """
    ......hy...
    .....ybbg..
    .....ybbg..
    ....wlyy...
    ..wwaallgy.
    .laawmmmvyg
    .smmmlmvv..
    .ssmmllvv..
    .vssslsvv..
    ..vsssvv...
    ....v......
    """)
    return s.plate()

def proof(large, small):
    sheet=Image.new('RGB',(750,300),'#111114')
    d=ImageDraw.Draw(sheet)
    f=lambda size: ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',size)
    d.text((20,14),'OXIDATION LENS  /  PIXEL PROOF',font=f(23),fill='white')
    d.text((20,47),'Native sizes at 100%  /  32 px enlarged below for inspection',font=f(15),fill='#b0b0bc')
    for n,(bg,grey) in enumerate([('#1b1921',False),('#faf7f3',False),('#1b1921',True),('#faf7f3',True)]):
        x=20+180*n
        d.rectangle((x,86,x+166,278),fill=bg,outline='#624884')
        ink='#f4f4f6' if n%2==0 else '#222229'
        d.text((x+8,94),('Dark' if n%2==0 else 'Light')+(' / gray' if grey else ' / color'),font=f(14),fill=ink)
        def composite(mark,size):
            b=Image.alpha_composite(Image.new('RGBA',(size,size),bg),mark.resize((size,size),Image.Resampling.LANCZOS)).convert('RGB')
            return ImageOps.grayscale(b).convert('RGB') if grey else b
        for mark,size,label,dx in [(small,16,'16 native',9),(large,16,'16 JAR',65),(large,32,'32 JAR',117)]:
            sheet.paste(composite(mark,size),(x+dx,123))
            d.text((x+dx,157),label,font=f(11),fill=ink)
        sheet.paste(composite(large,32).resize((96,96),Image.Resampling.NEAREST),(x+37,176))
    return sheet

if __name__=='__main__':
    base=mark32()
    small=mark16()
    final=base.resize((128,128),Image.Resampling.NEAREST)
    final.save(ASSET,optimize=True)
    small.save(MEDIA/'oxidation-lens-16.png',optimize=True)
    proof(final,small).save(MEDIA/'05-icon-proof.png',optimize=True)
